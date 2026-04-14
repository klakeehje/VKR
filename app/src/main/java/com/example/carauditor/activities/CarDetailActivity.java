package com.example.carauditor.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.carauditor.R;

public class CarDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_detail);

        // Получаем переданный ID автомобиля
        int carId = getIntent().getIntExtra("CAR_ID", -1);

        // Пока просто показываем ID
        TextView tvInfo = findViewById(R.id.tvCarInfo);
        tvInfo.setText("Детальная информация об автомобиле #" + carId);

        // TODO: В будущем здесь будем получать данные из базы данных
    }
}