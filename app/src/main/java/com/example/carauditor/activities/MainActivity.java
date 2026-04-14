package com.example.carauditor.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.carauditor.R;
import com.example.carauditor.adapters.CarAdapter;
import com.example.carauditor.data.AppDatabase;
import com.example.carauditor.models.Car;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int ADD_CAR_REQUEST = 1;
    private RecyclerView recyclerViewCars;
    private CarAdapter carAdapter;
    private List<Car> carList = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        initViews();
        setupRecyclerView();
        loadCars();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCars();
    }

    private void loadCars() {
        carList = db.carDao().getAllCars();
        carAdapter.updateData(carList);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        recyclerViewCars = findViewById(R.id.recyclerViewCars);
        FloatingActionButton fabAddCar = findViewById(R.id.fabAddCar);

        fabAddCar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddCarActivity.class);
            startActivityForResult(intent, ADD_CAR_REQUEST);
        });
    }

    private void setupRecyclerView() {
        carAdapter = new CarAdapter(carList, new CarAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Car car) {
                Intent intent = new Intent(MainActivity.this, AuctionSheetActivity.class);
                intent.putExtra("CAR_ID", car.getId());
                intent.putExtra("CAR_NAME", car.getBrand() + " " + car.getModel() + " (" + car.getYear() + ")");
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Car car) {
                db.carDao().delete(car);
                loadCars();
                Toast.makeText(MainActivity.this, "Автомобиль удален", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerViewCars.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCars.setAdapter(carAdapter);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_CAR_REQUEST && resultCode == RESULT_OK && data != null) {
            String vin = data.getStringExtra("VIN");
            String brand = data.getStringExtra("BRAND");
            String model = data.getStringExtra("MODEL");
            int year = data.getIntExtra("YEAR", 0);
            int mileage = data.getIntExtra("MILEAGE", 0);
            String color = data.getStringExtra("COLOR");

            Car newCar = new Car(vin, brand, model, year, mileage);
            newCar.setColor(color); // СОХРАНЯЕМ ЦВЕТ
            
            db.carDao().insert(newCar);
            loadCars();

            Toast.makeText(this, "Добавлен: " + brand + " " + model, Toast.LENGTH_SHORT).show();
        }
    }
}
