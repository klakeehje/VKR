package com.example.carauditor.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.carauditor.R;
import com.example.carauditor.models.Car;
import java.util.List;

public class CarAdapter extends RecyclerView.Adapter<CarAdapter.CarViewHolder> {

    private List<Car> carList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Car car);
        void onItemLongClick(Car car);
    }

    public CarAdapter(List<Car> carList, OnItemClickListener listener) {
        this.carList = carList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car, parent, false);
        return new CarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarViewHolder holder, int position) {
        Car car = carList.get(position);
        holder.bind(car, listener);
    }

    @Override
    public int getItemCount() {
        return carList.size();
    }

    public void updateData(List<Car> newCars) {
        carList = newCars;
        notifyDataSetChanged();
    }

    static class CarViewHolder extends RecyclerView.ViewHolder {
        TextView tvCarName, tvVin, tvYearMileage;
        View viewColorIndicator;

        CarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCarName = itemView.findViewById(R.id.tvCarName);
            tvVin = itemView.findViewById(R.id.tvVin);
            tvYearMileage = itemView.findViewById(R.id.tvYearMileage);
            viewColorIndicator = itemView.findViewById(R.id.viewColorIndicator);
        }

        void bind(final Car car, final OnItemClickListener listener) {
            tvCarName.setText(String.format("%s %s", car.getBrand(), car.getModel()));
            tvVin.setText(car.getVin());
            tvYearMileage.setText(String.format("%d г. • %d км", car.getYear(), car.getMileage()));

            // Установка цвета индикатора
            int color = parseColorName(car.getColor());
            viewColorIndicator.getBackground().setTint(color);

            itemView.setOnClickListener(v -> listener.onItemClick(car));
            itemView.setOnLongClickListener(v -> {
                listener.onItemLongClick(car);
                return true;
            });
        }

        private int parseColorName(String colorName) {
            if (colorName == null) return Color.GRAY;
            switch (colorName) {
                case "Белый": return Color.WHITE;
                case "Черный": return Color.BLACK;
                case "Серебристый": return Color.parseColor("#C0C0C0");
                case "Серый": return Color.GRAY;
                case "Красный": return Color.RED;
                case "Синий": return Color.BLUE;
                case "Зеленый": return Color.parseColor("#4CAF50");
                case "Бежевый": return Color.parseColor("#F5F5DC");
                case "Коричневый": return Color.parseColor("#795548");
                case "Желтый": return Color.YELLOW;
                default: return Color.GRAY;
            }
        }
    }
}
