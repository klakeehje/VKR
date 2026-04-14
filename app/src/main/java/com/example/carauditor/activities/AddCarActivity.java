package com.example.carauditor.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.example.carauditor.R;
import java.util.Calendar;

public class AddCarActivity extends AppCompatActivity {

    private TextInputEditText etVin, etBrand, etModel, etYear, etMileage;
    private Spinner spnColor;
    private final String[] COLORS = {"Белый", "Черный", "Серебристый", "Серый", "Красный", "Синий", "Зеленый", "Бежевый", "Коричневый", "Желтый"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_car);

        initViews();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Добавить автомобиль");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initViews() {
        etVin = findViewById(R.id.etVin);
        etBrand = findViewById(R.id.etBrand);
        etModel = findViewById(R.id.etModel);
        etYear = findViewById(R.id.etYear);
        etMileage = findViewById(R.id.etMileage);
        spnColor = findViewById(R.id.spnColor);
        Button btnSaveCar = findViewById(R.id.btnSaveCar);

        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, COLORS);
        spnColor.setAdapter(colorAdapter);

        btnSaveCar.setOnClickListener(this::saveCar);
    }

    private void saveCar(View v) {
        if (!validateFields()) {
            return;
        }

        String vin = etVin.getText().toString().trim().toUpperCase();
        String brand = etBrand.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        int year = Integer.parseInt(etYear.getText().toString().trim());
        int mileage = Integer.parseInt(etMileage.getText().toString().trim());
        String color = spnColor.getSelectedItem().toString();

        Intent resultIntent = new Intent();
        resultIntent.putExtra("VIN", vin);
        resultIntent.putExtra("BRAND", brand);
        resultIntent.putExtra("MODEL", model);
        resultIntent.putExtra("YEAR", year);
        resultIntent.putExtra("MILEAGE", mileage);
        resultIntent.putExtra("COLOR", color);

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private boolean validateFields() {
        boolean isValid = true;

        // Сбрасываем ошибки
        clearErrors();

        // Валидация VIN (обычно >10 символов)
        String vin = etVin.getText().toString().trim();
        if (vin.isEmpty()) {
            showError(etVin, "Введите VIN код");
            isValid = false;
        } else if (vin.length() < 10) {
            showError(etVin, "VIN должен содержать > 9 символов");
            isValid = false;
        }

        // Валидация Марки
        if (etBrand.getText().toString().trim().isEmpty()) {
            showError(etBrand, "Укажите марку");
            isValid = false;
        }

        // Валидация Модели
        if (etModel.getText().toString().trim().isEmpty()) {
            showError(etModel, "Укажите модель");
            isValid = false;
        }

        // Валидация Года
        String yearStr = etYear.getText().toString().trim();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        if (yearStr.isEmpty()) {
            showError(etYear, "Введите год");
            isValid = false;
        } else {
            int year = Integer.parseInt(yearStr);
            if (year < 1900 || year > 2026) {
                showError(etYear, "Некорректный год");
                isValid = false;
            }
        }

        // Валидация Пробега
        if (etMileage.getText().toString().trim().isEmpty()) {
            showError(etMileage, "Введите пробег");
            isValid = false;
        }

        return isValid;
    }

    private void showError(TextInputEditText editText, String error) {
        View parent = (View) editText.getParent().getParent();
        if (parent instanceof TextInputLayout) {
            ((TextInputLayout) parent).setError(error);
        } else {
            editText.setError(error);
        }
    }

    private void clearErrors() {
        TextInputEditText[] fields = {etVin, etBrand, etModel, etYear, etMileage};
        for (TextInputEditText field : fields) {
            View parent = (View) field.getParent().getParent();
            if (parent instanceof TextInputLayout) {
                ((TextInputLayout) parent).setError(null);
            } else {
                field.setError(null);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        setResult(RESULT_CANCELED);
        finish();
        return true;
    }
}
