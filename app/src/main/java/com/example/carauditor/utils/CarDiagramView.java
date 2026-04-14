package com.example.carauditor.utils;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class CarDiagramView extends View {

    public enum CarPart {
        // ВИД СВЕРХУ - левая сторона
        FRONT_BUMPER_LEFT("Левый передний бампер", 0.3f, 0.7f, 0.4f, 0.9f),
        FRONT_FENDER_LEFT("Левое переднее крыло", 0.4f, 0.5f, 0.5f, 0.7f),
        DOOR_FRONT_LEFT("Левая передняя дверь", 0.5f, 0.4f, 0.6f, 0.7f),
        DOOR_REAR_LEFT("Левая задняя дверь", 0.6f, 0.4f, 0.7f, 0.7f),
        QUARTER_PANEL_LEFT("Левая задняя арка", 0.7f, 0.5f, 0.8f, 0.7f),
        REAR_BUMPER_LEFT("Левый задний бампер", 0.8f, 0.7f, 0.9f, 0.9f),

        // ВИД СВЕРХУ - правая сторона
        FRONT_BUMPER_RIGHT("Правый передний бампер", 0.3f, 0.1f, 0.4f, 0.3f),
        FRONT_FENDER_RIGHT("Правое переднее крыло", 0.4f, 0.3f, 0.5f, 0.5f),
        DOOR_FRONT_RIGHT("Правая передняя дверь", 0.5f, 0.3f, 0.6f, 0.6f),
        DOOR_REAR_RIGHT("Правая задняя дверь", 0.6f, 0.3f, 0.7f, 0.6f),
        QUARTER_PANEL_RIGHT("Правая задняя арка", 0.7f, 0.3f, 0.8f, 0.5f),
        REAR_BUMPER_RIGHT("Правый задний бампер", 0.8f, 0.1f, 0.9f, 0.3f),

        // ЦЕНТРАЛЬНЫЕ ЧАСТИ (вид сверху)
        HOOD("Капот", 0.4f, 0.4f, 0.6f, 0.6f),
        ROOF("Крыша", 0.5f, 0.4f, 0.7f, 0.6f),
        TRUNK("Крышка багажника", 0.7f, 0.4f, 0.8f, 0.6f);

        private final String name;
        private final float left, top, right, bottom;

        CarPart(String name, float left, float top, float right, float bottom) {
            this.name = name;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public String getName() { return name; }
        public float getLeft() { return left; }
        public float getTop() { return top; }
        public float getRight() { return right; }
        public float getBottom() { return bottom; }
    }

    private Map<CarPart, String> partGrades = new HashMap<>();
    private Map<CarPart, RectF> partBounds = new HashMap<>();
    private CarPart selectedPart = null;
    private OnPartClickListener listener;

    private Paint paintOutline;
    private Paint paintText;
    private Paint[] gradePaints = new Paint[4];
    private Paint carPaint;

    public interface OnPartClickListener {
        void onPartClicked(CarPart part);
    }

    public CarDiagramView(Context context) {
        super(context);
        init();
    }

    public CarDiagramView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CarDiagramView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Цвета для оценок
        int[] colors = {
                Color.parseColor("#4CAF50"), // A - Зеленый (0)
                Color.parseColor("#FFEB3B"), // B - Желтый (1)
                Color.parseColor("#FF9800"), // C - Оранжевый (2)
                Color.parseColor("#F44336")  // D - Красный (3)
        };

        for (int i = 0; i < 4; i++) {
            gradePaints[i] = new Paint();
            gradePaints[i].setColor(colors[i]);
            gradePaints[i].setStyle(Paint.Style.FILL);
            gradePaints[i].setAlpha(180);
        }

        // Краска для автомобиля
        carPaint = new Paint();
        carPaint.setColor(Color.LTGRAY);
        carPaint.setStyle(Paint.Style.FILL);

        // Контур
        paintOutline = new Paint();
        paintOutline.setColor(Color.BLACK);
        paintOutline.setStyle(Paint.Style.STROKE);
        paintOutline.setStrokeWidth(2f);

        // Текст
        paintText = new Paint();
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(20f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintText.setTypeface(Typeface.DEFAULT_BOLD);

        // Инициализация оценок
        for (CarPart part : CarPart.values()) {
            partGrades.put(part, "B");
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Очищаем холст
        canvas.drawColor(Color.WHITE);

        // Рисуем схему автомобиля ВИД СВЕРХУ
        drawCarTopView(canvas, width, height);

        // Рисуем зоны оценки поверх
        drawPartZones(canvas, width, height);

        // Рисуем выделение выбранной части
        if (selectedPart != null && partBounds.containsKey(selectedPart)) {
            drawSelection(canvas, selectedPart);
        }

        // Легенда
        drawLegend(canvas, width, height);
    }

    private void drawCarTopView(Canvas canvas, int width, int height) {
        // Рисуем автомобиль ВИДОМ СВЕРХУ

        Paint outlinePaint = new Paint();
        outlinePaint.setColor(Color.DKGRAY);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(3f);

        // Основные размеры
        int carWidth = (int) (width * 0.6);
        int carLength = (int) (height * 0.8);
        int carLeft = (width - carWidth) / 2;
        int carTop = (height - carLength) / 2;

        // Кузов автомобиля (вид сверху - прямоугольник со скруглениями)
        RectF carBody = new RectF(carLeft, carTop, carLeft + carWidth, carTop + carLength);
        canvas.drawRoundRect(carBody, 20, 20, carPaint);
        canvas.drawRoundRect(carBody, 20, 20, outlinePaint);

        // Деление на части (вид сверху)
        Paint dividerPaint = new Paint();
        dividerPaint.setColor(Color.GRAY);
        dividerPaint.setStyle(Paint.Style.STROKE);
        dividerPaint.setStrokeWidth(1f);

        // Вертикальные линии - деление на двери/крылья
        int partWidth = carWidth / 8;

        for (int i = 1; i < 8; i++) {
            int x = carLeft + partWidth * i;
            canvas.drawLine(x, carTop, x, carTop + carLength, dividerPaint);
        }

        // Горизонтальные линии - деление на капот/салон/багажник
        int partHeight = carLength / 6;

        for (int i = 1; i < 6; i++) {
            int y = carTop + partHeight * i;
            canvas.drawLine(carLeft, y, carLeft + carWidth, y, dividerPaint);
        }

        // Подписи основных частей
        Paint textPaint = new Paint();
        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextSize(14f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        // Капот
        canvas.drawText("КАПОТ",
                carLeft + carWidth / 2,
                carTop + partHeight * 1.5f,
                textPaint);

        // Салон
        canvas.drawText("САЛОН",
                carLeft + carWidth / 2,
                carTop + partHeight * 3.5f,
                textPaint);

        // Багажник
        canvas.drawText("БАГАЖНИК",
                carLeft + carWidth / 2,
                carTop + partHeight * 5.2f,
                textPaint);

        // Стрелка направления движения
        drawDirectionArrow(canvas, carLeft + carWidth / 2, carTop - 30);
    }

    private void drawDirectionArrow(Canvas canvas, int centerX, int y) {
        Paint arrowPaint = new Paint();
        arrowPaint.setColor(Color.RED);
        arrowPaint.setStyle(Paint.Style.FILL);

        // Стрелка направления движения (перед автомобиля)
        Path arrow = new Path();
        arrow.moveTo(centerX, y);
        arrow.lineTo(centerX - 20, y + 40);
        arrow.lineTo(centerX + 20, y + 40);
        arrow.close();

        canvas.drawPath(arrow, arrowPaint);

        // Текст "ПЕРЕД"
        Paint textPaint = new Paint();
        textPaint.setColor(Color.RED);
        textPaint.setTextSize(16f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("ПЕРЕД", centerX, y + 70, textPaint);
    }

    private void drawPartZones(Canvas canvas, int width, int height) {
        partBounds.clear();

        for (CarPart part : CarPart.values()) {
            // Рассчитываем реальные координаты
            int left = (int) (part.getLeft() * width);
            int top = (int) (part.getTop() * height);
            int right = (int) (part.getRight() * width);
            int bottom = (int) (part.getBottom() * height);

            RectF bounds = new RectF(left, top, right, bottom);
            partBounds.put(part, bounds);

            // Получаем оценку и цвет
            String grade = partGrades.get(part);
            int paintIndex = getPaintIndexForGrade(grade);

            // Рисуем цветную зону
            if (paintIndex >= 0) {
                // Скругленные прямоугольники
                canvas.drawRoundRect(bounds, 8, 8, gradePaints[paintIndex]);
                canvas.drawRoundRect(bounds, 8, 8, paintOutline);

                // Буква оценки
                String gradeLetter = grade != null ? grade : "B";
                canvas.drawText(gradeLetter,
                        bounds.centerX(), bounds.centerY(), paintText);

                // Название части (сокращенно)
                String shortName = getShortPartName(part.getName());
                Paint namePaint = new Paint();
                namePaint.setColor(Color.DKGRAY);
                namePaint.setTextSize(10f);
                namePaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(shortName,
                        bounds.centerX(), bounds.bottom + 15, namePaint);
            }
        }
    }

    private String getShortPartName(String fullName) {
        // Сокращаем названия для отображения на схеме
        if (fullName.contains("бампер")) return "БАМП";
        if (fullName.contains("крыло")) return "КРЫЛ";
        if (fullName.contains("дверь")) return "ДВЕР";
        if (fullName.contains("арка")) return "АРКА";
        if (fullName.contains("капот")) return "КАПОТ";
        if (fullName.contains("крыша")) return "КРЫША";
        if (fullName.contains("багажник")) return "БАГ";
        return fullName.substring(0, Math.min(4, fullName.length()));
    }

    private void drawSelection(Canvas canvas, CarPart part) {
        RectF bounds = partBounds.get(part);
        if (bounds != null) {
            Paint selectionPaint = new Paint();
            selectionPaint.setColor(Color.BLUE);
            selectionPaint.setStyle(Paint.Style.STROKE);
            selectionPaint.setStrokeWidth(4f);

            canvas.drawRoundRect(bounds, 8, 8, selectionPaint);

            // Подсветка
            Paint highlightPaint = new Paint();
            highlightPaint.setColor(Color.parseColor("#E3F2FD"));
            highlightPaint.setStyle(Paint.Style.FILL);
            highlightPaint.setAlpha(100);
            canvas.drawRoundRect(bounds, 8, 8, highlightPaint);
        }
    }

    private void drawLegend(Canvas canvas, int width, int height) {
        int legendTop = height - 100;
        int legendLeft = 20;
        int boxSize = 20;
        int spacing = 5;

        Paint legendText = new Paint();
        legendText.setColor(Color.BLACK);
        legendText.setTextSize(14f);

        // Заголовок
        canvas.drawText("ОЦЕНКИ:", legendLeft, legendTop - 5, legendText);

        // Легенда в 2 колонки
        String[] gradeLabels = {"A - Нет повреждений", "B - Мелкие",
                "C - Средние", "D - Серьезные"};

        for (int i = 0; i < 4; i++) {
            int col = i / 2;
            int row = i % 2;

            int x = legendLeft + col * (width / 3);
            int y = legendTop + row * (boxSize + spacing + 5);

            // Цветной квадрат
            canvas.drawRect(x, y, x + boxSize, y + boxSize, gradePaints[i]);
            canvas.drawRect(x, y, x + boxSize, y + boxSize, paintOutline);

            // Текст
            canvas.drawText(gradeLabels[i],
                    x + boxSize + spacing,
                    y + boxSize - 3, legendText);
        }
    }

    private int getPaintIndexForGrade(String grade) {
        if (grade == null) return 1;

        switch (grade) {
            case "A": return 0;
            case "B": return 1;
            case "C": return 2;
            case "D": return 3;
            default: return 1;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();

            // Проверяем, какая часть была нажата
            for (Map.Entry<CarPart, RectF> entry : partBounds.entrySet()) {
                if (entry.getValue().contains(x, y)) {
                    selectedPart = entry.getKey();
                    invalidate();

                    if (listener != null) {
                        listener.onPartClicked(selectedPart);
                    }
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }

    // Публичные методы

    public void setGrade(CarPart part, String grade) {
        partGrades.put(part, grade);
        invalidate();
    }

    public String getGrade(CarPart part) {
        return partGrades.get(part);
    }

    public void setAllGrades(Map<CarPart, String> grades) {
        partGrades.putAll(grades);
        invalidate();
    }

    public Map<CarPart, String> getAllGrades() {
        return new HashMap<>(partGrades);
    }

    public void setOnPartClickListener(OnPartClickListener listener) {
        this.listener = listener;
    }

    public CarPart getSelectedPart() {
        return selectedPart;
    }

    public void clearSelection() {
        selectedPart = null;
        invalidate();
    }

    public void resetAllGrades() {
        for (CarPart part : CarPart.values()) {
            partGrades.put(part, "B");
        }
        selectedPart = null;
        invalidate();
    }

    // Метод для получения названия выбранной части
    public String getSelectedPartName() {
        return selectedPart != null ? selectedPart.getName() : "";
    }
}