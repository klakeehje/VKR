package com.example.carauditor.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.carauditor.R;
import com.example.carauditor.models.WeightedFeature;
import com.example.carauditor.utils.CarFeatureConstants;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.HashSet;
import java.util.Set;

public class SettingsActivity extends AppCompatActivity {

    private ChipGroup chipGroupPrefs;
    private Button btnShowAllFeatures;
    private Set<String> weightedFeaturesSet = new HashSet<>(); //
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        
        initViews();
        loadPreferences();
        setupLogic();
    }

    private void initViews() {
        chipGroupPrefs = findViewById(R.id.chipGroupPrefs);
        btnShowAllFeatures = findViewById(R.id.btnShowAllFeatures);

        findViewById(R.id.btnSavePrefs).setOnClickListener(v -> savePreferences());
        findViewById(R.id.btnBackFromSettings).setOnClickListener(v -> finish());
    }

    private void setupLogic() {
        // Кнопка показа всех опций для выбора предпочтений
        btnShowAllFeatures.setOnClickListener(v -> showAllFeaturesDialog());
    }

    private void showAllFeaturesDialog() {
        String[] features = CarFeatureConstants.ALL_FEATURES;

        boolean[] checkedItems = new boolean[features.length];

        // отмечаем уже выбранные
        for (int i = 0; i < features.length; i++) {
            String name = features[i];
            for (String s : weightedFeaturesSet) {
                if (s.startsWith(name + ":")) {
                    checkedItems[i] = true;
                    break;
                }
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите ваши предпочтения");

        builder.setMultiChoiceItems(features, checkedItems, (dialog, which, isChecked) -> {
            String selected = features[which];

            if (isChecked) {
                showWeightDialog(selected);
            } else {
                removeFeatureByName(selected);
            }
        });

        builder.setPositiveButton("Готово", null);
        builder.setNegativeButton("Закрыть", null);

        builder.show();
    }

    private void showWeightDialog(String featureName) {
        String[] options = {"Низкая (Желательно)", "Средняя (Важно)", "Высокая (Критично)"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Важность: " + featureName);
        builder.setItems(options, (dialog, which) -> {
            int weight = which + 1; // 1, 2 или 3
            addWeightedChip(new WeightedFeature(featureName, weight));
        });
        builder.show();
    }

    private void addWeightedChip(WeightedFeature feature) {
        removeFeatureByName(feature.getName());

        weightedFeaturesSet.add(feature.toString());
        
        Chip chip = new Chip(this);
        chip.setText(feature.getName() + " (" + feature.getWeightLabel() + ")");
        chip.setCloseIconVisible(true);
        
        // Цвет чипа в зависимости от веса
        if (feature.getWeight() == 3) chip.setChipBackgroundColorResource(android.R.color.holo_red_light);
        else if (feature.getWeight() == 2) chip.setChipBackgroundColorResource(android.R.color.holo_orange_light);
        
        chip.setOnCloseIconClickListener(v -> {
            chipGroupPrefs.removeView(chip);
            weightedFeaturesSet.remove(feature.toString());
        });
        chipGroupPrefs.addView(chip);
    }

    private void removeFeatureByName(String name) {
        String toRemove = null;
        for (String s : weightedFeaturesSet) {
            if (s.startsWith(name + ":")) {
                toRemove = s;
                break;
            }
        }
        if (toRemove != null) {
            weightedFeaturesSet.remove(toRemove);
            // Удаляем визуально
            for (int i = 0; i < chipGroupPrefs.getChildCount(); i++) {
                Chip c = (Chip) chipGroupPrefs.getChildAt(i);
                if (c.getText().toString().startsWith(name)) {
                    chipGroupPrefs.removeView(c);
                    break;
                }
            }
        }
    }

    private void loadPreferences() {
        Set<String> saved = prefs.getStringSet("preferred_features", new HashSet<>());
        for (String s : saved) {
            addWeightedChip(WeightedFeature.fromString(s));
        }
    }

    private void savePreferences() {
        prefs.edit().putStringSet("preferred_features", weightedFeaturesSet).apply();
        Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show();
        finish();
    }
}
