package com.example.carauditor.activities;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.example.carauditor.R;
import com.example.carauditor.data.AppDatabase;
import com.example.carauditor.models.AuctionSheet;
import com.example.carauditor.models.Car;
import com.example.carauditor.models.WeightedFeature;
import com.example.carauditor.utils.CarFeatureConstants;
import com.example.carauditor.utils.PdfReportManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AuctionSheetActivity extends AppCompatActivity {

    private AuctionSheet auctionSheet;
    private Car currentCar;
    private AppDatabase db;
    private Map<String, View> partViews = new HashMap<>();
    private String currentSelectedPart = null;
    private String currentPhotoPath;

    // UI
    private TextView tvCarInfo, tvSelectedPart, tvFinalGradeValue, tvMatchValue;
    private Button btnSelectPartGrades, btnGeneratePdf, btnShowAllFeaturesSheet;
    private ChipGroup chipGroupPartGrades, chipGroupFeatures;
    private ImageButton btnPartCamera;
    private ImageView ivPartPhotoPreview;
    private EditText etSpecialNotes;
    private CheckBox chkAccident, chkFlood;
    private TableLayout tableExterior;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    private final String[] CODES = {"A1", "A2", "A3", "U1", "U2", "U3", "B1", "B2", "W1", "W2", "W3", "S1", "S2", "C1", "C2", "P", "X", "XX"};
    private final String[] CODES_FULL = {"A1 (Царапина S)", "A2 (Средняя)", "A3 (Крупная)", "U1 (Вмятина S)", "U2 (Средняя)", "U3 (Крупная)", "B1 (Вмятина+царапина)", "B2 (Сильная)", "W1 (Окрас)", "W2 (Заметный)", "W3 (Плохой)", "S1 (Налет)", "S2 (Ржавчина)", "C1 (Коррозия)", "C2 (Сквозная)", "P (Выгорание)", "X (Замена)", "XX (Заменено)"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auction_sheet);

        db = AppDatabase.getDatabase(this);
        initLaunchers();

        int carId = getIntent().getIntExtra("CAR_ID", 1);
        String carName = getIntent().getStringExtra("CAR_NAME");
        
        currentCar = db.carDao().getCarById(carId);

        auctionSheet = db.auctionSheetDao().getAuctionSheetByCarId(carId);
        if (auctionSheet == null) {
            auctionSheet = new AuctionSheet(carId);
            auctionSheet.setInspectionDate(new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date()));
        }

        initViews(carName);
        setupPartViews();
        setupListeners();
        setupExteriorTable();
        restoreSavedData();
        updateBottomPanel();
    }

    private void initLaunchers() {
        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) dispatchTakePictureIntent();
        });

        cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                if (currentSelectedPart != null && currentPhotoPath != null) {
                    auctionSheet.getDamageInfo(currentSelectedPart).setPhotoPath(currentPhotoPath);
                    ivPartPhotoPreview.setImageURI(Uri.parse(currentPhotoPath));
                    ivPartPhotoPreview.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void initViews(String carName) {
        tvCarInfo = findViewById(R.id.tvCarInfo);
        tvCarInfo.setText("Аукционный лист: " + (carName != null ? carName : ""));
        tvSelectedPart = findViewById(R.id.tvSelectedPart);
        tvFinalGradeValue = findViewById(R.id.tvFinalGradeValue);
        tvMatchValue = findViewById(R.id.tvMatchValue);
        btnSelectPartGrades = findViewById(R.id.btnSelectPartGrades);
        chipGroupPartGrades = findViewById(R.id.chipGroupPartGrades);
        btnPartCamera = findViewById(R.id.btnPartCamera);
        ivPartPhotoPreview = findViewById(R.id.ivPartPhotoPreview);
        chipGroupFeatures = findViewById(R.id.chipGroupFeatures);
        btnShowAllFeaturesSheet = findViewById(R.id.btnShowAllFeaturesSheet);
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf);
        etSpecialNotes = findViewById(R.id.etSpecialNotes);
        chkAccident = findViewById(R.id.chkAccident);
        chkFlood = findViewById(R.id.chkFlood);
        tableExterior = findViewById(R.id.tableExterior);
    }

    private void setupListeners() {
        for (View view : partViews.values()) {
            view.setOnClickListener(v -> onPartSelected((String) v.getTag(), v));
        }
        btnSelectPartGrades.setOnClickListener(v -> showMultiGradeDialog());
        btnPartCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) dispatchTakePictureIntent();
            else requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> { saveAuctionSheet(); finish(); });
        
        CompoundButton.OnCheckedChangeListener instantUpdate = (buttonView, isChecked) -> updateBottomPanel();
        chkAccident.setOnCheckedChangeListener(instantUpdate);
        chkFlood.setOnCheckedChangeListener(instantUpdate);
        
        btnShowAllFeaturesSheet.setOnClickListener(v -> showAllFeaturesDialog());
        btnGeneratePdf.setOnClickListener(v -> generatePdfReport());
    }

    private void showAllFeaturesDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Опции комплектации");

        String[] features = CarFeatureConstants.ALL_FEATURES;

        boolean[] checkedItems = new boolean[features.length];

        // отмечаем уже выбранные
        for (int i = 0; i < features.length; i++) {
            checkedItems[i] = auctionSheet.getSelectedFeatures().contains(features[i]);
        }

        builder.setMultiChoiceItems(features, checkedItems, (dialog, which, isChecked) -> {
            String selected = features[which];

            if (isChecked) {
                if (!auctionSheet.getSelectedFeatures().contains(selected)) {
                    auctionSheet.getSelectedFeatures().add(selected);
                    addChipToFeatures(selected);
                }
            } else {
                auctionSheet.getSelectedFeatures().remove(selected);
            }

            updateBottomPanel();
        });

        builder.setPositiveButton("Готово", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Закрыть", null);

        builder.show();
    }


    private void addChipToFeatures(String feat) {
        Chip c = new Chip(this);
        c.setText(feat);
        c.setCloseIconVisible(true);
        c.setOnCloseIconClickListener(v -> {
            chipGroupFeatures.removeView(c);
            auctionSheet.getSelectedFeatures().remove(feat);
            updateBottomPanel();
        });
        chipGroupFeatures.addView(c);
    }

    private void generatePdfReport() {
        if (currentCar == null) return;
        saveAuctionSheet();
        
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        
        // 1. Заголовок
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(17f);
        String title = "ОТЧЁТ ОСМОТРА АВТОМОБИЛЯ";
        float titleWidth = paint.measureText(title);
        canvas.drawText(title, (595f - titleWidth) / 2f, 45f, paint);
        
        // 2. Инфо об авто
        paint.setTextSize(12f);
        paint.setTypeface(Typeface.DEFAULT);
        float y = 90f;
        canvas.drawText("Автомобиль: " + currentCar.getBrand() + " " + currentCar.getModel(), 40f, y, paint); y+=20f;
        canvas.drawText("VIN: " + currentCar.getVin(), 40f, y, paint); y+=20f;
        canvas.drawText("Год: " + currentCar.getYear() + " | Пробег: " + currentCar.getMileage() + " км", 40f, y, paint); y+=20f;
        canvas.drawText("Цвет: " + (currentCar.getColor() != null ? currentCar.getColor() : "-"), 40f, y, paint);
        
        // 3. Результат
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawRect(380f, 75f, 550f, 145f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(10f);
        canvas.drawText("GRADE / ОЦЕНКА", 410f, 95f, paint);
        paint.setTextSize(30f);
        paint.setColor(Color.RED);
        canvas.drawText(auctionSheet.getOverallGrade(), 440f, 130f, paint);
        paint.setColor(Color.BLACK);
        
        // 4. СХЕМА АВТОМОБИЛЯ
        PdfReportManager.drawCarDiagram(canvas, this, auctionSheet);
        
        // 5. Таблица дефектов
        y = 580f;
        paint.setTextSize(12f);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("ПОВРЕЖДЕНИЯ КУЗОВА:", 40f, y, paint); y+=20f;
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(10f);
        
        int count = 0;
        for (Map.Entry<String, String> entry : auctionSheet.getExteriorGrades().entrySet()) {
            if (entry.getValue().equals("---")) continue;
            String text = PdfReportManager.getPartDisplayName(entry.getKey()) + ": " + entry.getValue();
            canvas.drawText(text, 40f + (count % 2 * 260f), y, paint);
            if (count % 2 != 0) y += 15f;
            count++;
        }
        if (count % 2 != 0) y += 20f; else y += 10f;

        // 6. Опции
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("КОМПЛЕКТАЦИЯ:", 40f, y, paint); y+=20f;
        paint.setTypeface(Typeface.DEFAULT);
        StringBuilder sb = new StringBuilder();
        for (String f : auctionSheet.getSelectedFeatures()) sb.append(f).append(", ");
        String features = sb.length() > 0 ? sb.substring(0, sb.length()-2) : "Стандарт";
        
        if (features.length() > 90) {
            canvas.drawText(features.substring(0, 90), 40f, y, paint); y+=15f;
            canvas.drawText(features.substring(90), 40f, y, paint);
        } else {
            canvas.drawText(features, 40f, y, paint);
        }
        y+=30f;

        // 7. ОСОБЫЕ ОТМЕТКИ
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("ОСОБЫЕ ОТМЕТКИ:", 40f, y, paint); y+=20f;
        paint.setTypeface(Typeface.DEFAULT);
        if(auctionSheet.isHasAccidentHistory()) canvas.drawText(" • История аварий: Да", 40f, y, paint);
        if(auctionSheet.isHasFloodDamage()) canvas.drawText(" • Затопление: Да", 200f, y, paint);
        y+=15f;
        String notes = auctionSheet.getSpecialNotes();
        canvas.drawText("Заметки: " + (notes.isEmpty() ? "-" : notes), 40f, y, paint);
        y += 25f;

        // 8. Легенда (расшифровка кодов повреждений)
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(11f);
        canvas.drawText("РАСШИФРОВКА ОБОЗНАЧЕНИЙ ПОВРЕЖДЕНИЙ:", 40f, y, paint); y += 16f;
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(9f);

        String[] legend = {
            "A1 - Царапина мелкая",
            "A2 - Царапина средняя",
            "A3 - Царапина крупная",
            "U1 - Вмятина мелкая",
            "U2 - Вмятина средняя",
            "U3 - Вмятина крупная",
            "B1 - Вмятина+царапина",
            "B2 - Вмятина+царапина сильная",
            "W1 - Окрас",
            "W2 - Окрас заметный",
            "W3 - Окрас плохой",
            "S1 - Налёт",
            "S2 - Ржавчина",
            "C1 - Коррозия",
            "C2 - Коррозия сквозная",
            "P - Выгорание",
            "X - Замена элемента",
            "XX - Заменено"
        };

        int rows = 6;
        int cols = 3;
        float colWidth = 170f;
        float startX = 40f;
        for (int i = 0; i < legend.length; i++) {
            int col = i / rows;
            int row = i % rows;
            canvas.drawText(legend[i], startX + col * colWidth, y + row * 13f, paint);
        }

        document.finishPage(page);

        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "CarReport_" + currentCar.getVin() + ".pdf");
        try {
            document.writeTo(new FileOutputStream(file));
            openPdf(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        document.close();
    }

    private void openPdf(File file) {
        Uri uri = FileProvider.getUriForFile(this, "com.example.carauditor.fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Просмотр отчета"));
    }

    private void showMultiGradeDialog() {
        if (currentSelectedPart == null) return;
        String currentGradesStr = auctionSheet.getExteriorGrade(currentSelectedPart);
        List<String> currentList = currentGradesStr.equals("---") ? new ArrayList<>() : new ArrayList<>(Arrays.asList(currentGradesStr.split(" ")));
        boolean[] checkedItems = new boolean[CODES.length];
        for (int i = 0; i < CODES.length; i++) if (currentList.contains(CODES[i])) checkedItems[i] = true;
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Дефекты: " + PdfReportManager.getPartDisplayName(currentSelectedPart));
        b.setMultiChoiceItems(CODES_FULL, checkedItems, (d, w, isC) -> checkedItems[w] = isC);
        b.setPositiveButton("OK", (d, w) -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODES.length; i++) if (checkedItems[i]) { if (sb.length() > 0) sb.append(" "); sb.append(CODES[i]); }
            String res = sb.length() == 0 ? "---" : sb.toString();
            auctionSheet.setExteriorGrade(currentSelectedPart, res);
            updatePartColor(currentSelectedPart, res); updateTableForPart(currentSelectedPart, res);
            refreshPartChips(res); updateBottomPanel();
        });
        b.setNeutralButton("Очистить", (d, w) -> {
            auctionSheet.setExteriorGrade(currentSelectedPart, "---");
            updatePartColor(currentSelectedPart, "---"); updateTableForPart(currentSelectedPart, "---");
            refreshPartChips("---"); updateBottomPanel();
        });
        b.show();
    }

    private void refreshPartChips(String gradesStr) {
        chipGroupPartGrades.removeAllViews();
        if (gradesStr == null || gradesStr.equals("---")) return;
        for (String code : gradesStr.split(" ")) {
            Chip chip = new Chip(this); chip.setText(code);
            chip.setChipBackgroundColorResource(android.R.color.holo_orange_light);
            chipGroupPartGrades.addView(chip);
        }
    }

    private void updateBottomPanel() {
        int matchPercent = calculateWeightedMatch();
        int penalty = 0;
        for (String gradesStr : auctionSheet.getExteriorGrades().values()) {
            if (gradesStr == null || gradesStr.equals("---")) continue;
            for (String code : gradesStr.split(" ")) {
                if (code.equals("A1") || code.equals("U1") || code.equals("S1")) penalty += 1;
                else if (code.equals("A2") || code.equals("U2") || code.equals("B1") || code.equals("W1")) penalty += 3;
                else if (code.equals("A3") || code.equals("U3") || code.equals("B2") || code.equals("W2")) penalty += 7;
                else if (code.equals("W3") || code.equals("S2") || code.equals("C1") || code.equals("P")) penalty += 12;
                else if (code.equals("C2") || code.equals("X")) penalty += 20;
                else if (code.equals("XX")) penalty += 5;
            }
        }
        String grade;
        if (chkAccident.isChecked() || chkFlood.isChecked()) grade = "RA";
        else if (penalty == 0 && matchPercent > 90) grade = "S";
        else if (penalty < 3) grade = "6";
        else if (penalty < 6) grade = "5";
        else if (penalty < 15) grade = "4.5";
        else if (penalty < 25) grade = "4";
        else if (penalty < 40) grade = "3.5";
        else if (penalty < 60) grade = "3";
        else grade = "2";
        auctionSheet.setOverallGrade(grade);
        tvFinalGradeValue.setText(grade);
        tvMatchValue.setText(matchPercent + "%");
    }

    private void onPartSelected(String part, View view) {
        currentSelectedPart = part;
        tvSelectedPart.setText("Выбрано: " + PdfReportManager.getPartDisplayName(part));
        btnSelectPartGrades.setEnabled(true); btnPartCamera.setEnabled(true);
        refreshPartChips(auctionSheet.getExteriorGrade(part));
        AuctionSheet.DamageInfo info = auctionSheet.getDamageInfo(part);
        if (info.getPhotoPath() != null) {
            ivPartPhotoPreview.setImageURI(Uri.parse(info.getPhotoPath()));
            ivPartPhotoPreview.setVisibility(View.VISIBLE);
        } else ivPartPhotoPreview.setVisibility(View.GONE);

        // Снимаем выделение со всех деталей, сохраняя их цвет
        for (Map.Entry<String, View> entry : partViews.entrySet()) {
            String key = entry.getKey();
            View v = entry.getValue();
            Integer currentColor = (Integer) v.getTag(R.id.tag_part_color);
            if (currentColor != null) {
                v.setBackgroundColor(currentColor);
            }
            v.setTag(R.id.tag_selected, false);
        }

        // Устанавливаем выделение на выбранную деталь
        view.setTag(R.id.tag_selected, true);
        applyPartVisual(view);
    }

    private void setupPartViews() {
        String[] keys = {"FRONT_FENDER_LEFT", "DOOR_FRONT_LEFT", "DOOR_REAR_LEFT", "QUARTER_PANEL_LEFT", "FRONT_FENDER_RIGHT", "DOOR_FRONT_RIGHT", "DOOR_REAR_RIGHT", "QUARTER_PANEL_RIGHT", "HOOD", "ROOF", "TRUNK", "FRONT_BUMPER", "REAR_BUMPER"};
        int[] ids = {R.id.overlayLeftFrontFender, R.id.overlayLeftFrontDoor, R.id.overlayLeftRearDoor, R.id.overlayLeftQuarterPanel, R.id.overlayRightFrontFender, R.id.overlayRightFrontDoor, R.id.overlayRightRearDoor, R.id.overlayRightQuarterPanel, R.id.overlayHood, R.id.overlayRoof, R.id.overlayTrunk, R.id.overlayFrontBumper, R.id.overlayRearBumper};
        for (int i = 0; i < ids.length; i++) {
            View v = findViewById(ids[i]);
            if (v != null) { partViews.put(keys[i], v); v.setTag(keys[i]); }
        }
    }

    private void setupExteriorTable() {
        tableExterior.removeAllViews();
        TableRow h = new TableRow(this); h.setBackgroundColor(Color.LTGRAY);
        TextView t1 = new TextView(this); t1.setText("Деталь"); t1.setPadding(10,10,10,10); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText("Коды"); t2.setPadding(10,10,10,10); t2.setTypeface(null, Typeface.BOLD);
        h.addView(t1); h.addView(t2);
        for (String key : partViews.keySet()) {
            TableRow row = new TableRow(this);
            TextView tvName = new TextView(this); tvName.setText(PdfReportManager.getPartDisplayName(key)); tvName.setPadding(10,10,10,10);
            TextView tvGrade = new TextView(this); tvGrade.setText("---"); tvGrade.setPadding(10,10,10,10); tvGrade.setGravity(android.view.Gravity.CENTER);
            row.addView(tvName); row.addView(tvGrade);
            tableExterior.addView(row);
        }
    }

    private void updateTableForPart(String partKey, String gradesStr) {
        String name = PdfReportManager.getPartDisplayName(partKey);
        for (int i = 1; i < tableExterior.getChildCount(); i++) {
            TableRow r = (TableRow) tableExterior.getChildAt(i);
            if (((TextView)r.getChildAt(0)).getText().toString().equals(name)) {
                TextView tvGrade = (TextView) r.getChildAt(1);
                tvGrade.setText(gradesStr != null ? gradesStr : "---");
                tvGrade.setTextColor((gradesStr == null || gradesStr.equals("---")) ? Color.BLACK : Color.RED);
                break;
            }
        }
    }

    private void restoreSavedData() {
        for (String k : partViews.keySet()) {
            String grade = auctionSheet.getExteriorGrade(k);
            updatePartColor(k, grade);
            updateTableForPart(k, grade);
        }
        for (String f : auctionSheet.getSelectedFeatures()) addChipToFeatures(f);
        etSpecialNotes.setText(auctionSheet.getSpecialNotes());
        chkAccident.setChecked(auctionSheet.isHasAccidentHistory());
        chkFlood.setChecked(auctionSheet.isHasFloodDamage());
    }

    private void updatePartColor(String p, String gradesStr) {
        View v = partViews.get(p);
        if (v != null) {
            int color = Color.parseColor("#4CAF50");
            if (gradesStr != null && !gradesStr.equals("---")) {
                if (gradesStr.contains("X") || gradesStr.contains("S2") || gradesStr.contains("C2")) color = Color.parseColor("#F44336");
                else if (gradesStr.contains("W") || gradesStr.contains("B")) color = Color.parseColor("#FF9800");
                else color = Color.parseColor("#FFEB3B");
            }
            // Сохраняем цвет в теге
            v.setTag(R.id.tag_part_color, color);
            v.setBackgroundColor(color);
            v.getBackground().setAlpha(120);
            // Если деталь выделена, обновляем визуал
            Boolean isSelected = (Boolean) v.getTag(R.id.tag_selected);
            if (Boolean.TRUE.equals(isSelected)) {
                applyPartVisual(v);
            }
        }
    }

    /**
     * Применяет визуальное оформление детали: цвет + рамку выделения если нужно.
     */
    private void applyPartVisual(View v) {
        Integer color = (Integer) v.getTag(R.id.tag_part_color);
        Boolean isSelected = (Boolean) v.getTag(R.id.tag_selected);

        if (color == null) return;

        if (Boolean.TRUE.equals(isSelected)) {
            // Создаём LayerDrawable: цвет + рамка выделения
            android.graphics.drawable.ColorDrawable colorDrawable = new android.graphics.drawable.ColorDrawable(color);
            colorDrawable.setAlpha(120);
            android.graphics.drawable.Drawable borderDrawable = ContextCompat.getDrawable(this, R.drawable.border_selected);
            LayerDrawable layerDrawable = new LayerDrawable(
                new android.graphics.drawable.Drawable[]{colorDrawable, borderDrawable}
            );
            v.setBackground(layerDrawable);
        } else {
            // Только цвет
            v.setBackgroundColor(color);
            v.getBackground().setAlpha(120);
        }
    }

    private void dispatchTakePictureIntent() {
        Intent ti = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (ti.resolveActivity(getPackageManager()) != null) {
            File f = null; try { f = createImageFile(); } catch (IOException e) {}
            if (f != null) {
                Uri u = FileProvider.getUriForFile(this, "com.example.carauditor.fileprovider", f);
                ti.putExtra(MediaStore.EXTRA_OUTPUT, u); cameraLauncher.launch(ti);
            }
        }
    }

    private File createImageFile() throws IOException {
        String s = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File d = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File i = File.createTempFile("JPEG_" + s + "_", ".jpg", d);
        currentPhotoPath = i.getAbsolutePath(); return i;
    }

    private int calculateWeightedMatch() {
        SharedPreferences p = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        Set<String> s = p.getStringSet("preferred_features", new HashSet<>());
        if (s.isEmpty()) return 0;
        int tp = 0, mw = 0;
        for (String str : s) {
            WeightedFeature wf = WeightedFeature.fromString(str); tp += wf.getWeight();
            if (auctionSheet.getSelectedFeatures().contains(wf.getName())) mw += wf.getWeight();
        }
        return tp > 0 ? (mw * 100 / tp) : 0;
    }

    private void saveAuctionSheet() {
        updateBottomPanel(); 
        auctionSheet.setSpecialNotes(etSpecialNotes.getText().toString());
        auctionSheet.setHasAccidentHistory(chkAccident.isChecked());
        auctionSheet.setHasFloodDamage(chkFlood.isChecked());
        db.auctionSheetDao().insert(auctionSheet);
    }
}
