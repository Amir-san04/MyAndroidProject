package com.example.weatherapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.CityViewHolder> {

    public interface OnCityDeleteListener {
        void onDelete(int position);
    }

    private final List<CityWeather>    cityList;
    private final OnCityDeleteListener deleteListener;

    public CityAdapter(List<CityWeather> cityList, OnCityDeleteListener listener) {
        this.cityList       = cityList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_city, parent, false);
        return new CityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CityViewHolder holder, int position) {
        CityWeather cw = cityList.get(position);

        holder.tvCityName.setText(cw.cityName);
        holder.tvTemperature.setText(cw.temperature);
        holder.tvDescription.setText(cw.description);

        // Доп. поля (влажность и ощущается как)
        if (!cw.hasError && !cw.temperature.equals("...")) {
            holder.tvDetails.setText("Ощущается " + cw.feelsLike + "  •  Влажность " + cw.humidity + "%");
            holder.tvDetails.setVisibility(View.VISIBLE);
        } else {
            holder.tvDetails.setVisibility(View.GONE);
        }

        // Цвет температуры
        int color;
        if (cw.hasError || cw.temperature.equals("...")) {
            color = 0xFF90A4AE; // серый
        } else {
            try {
                double temp = Double.parseDouble(cw.temperature.replace("°C", ""));
                if      (temp <= 0)   color = 0xFF42A5F5; // синий — мороз
                else if (temp <= 10)  color = 0xFF26C6DA; // голубой — холодно
                else if (temp <= 20)  color = 0xFF66BB6A; // зелёный — тепло
                else if (temp <= 30)  color = 0xFFFFCA28; // жёлтый — тепло
                else                  color = 0xFFEF5350; // красный — жарко
            } catch (NumberFormatException e) {
                color = 0xFF90A4AE;
            }
        }
        holder.tvTemperature.setTextColor(color);

        // Иконка погоды
        holder.tvWeatherIcon.setText(getWeatherIcon(cw.description));

        // Клик по карточке — переход к деталям
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CityDetailActivity.class);
            intent.putExtra("city_name", cw.cityName);
            v.getContext().startActivity(intent);
        });

        // Кнопка удаления
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) {
                deleteListener.onDelete(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cityList.size();
    }

    /** Возвращает эмодзи по описанию погоды */
    private String getWeatherIcon(String description) {
        if (description == null) return "🌡";
        String d = description.toLowerCase();
        if (d.contains("гроз") || d.contains("thunder"))    return "⛈";
        if (d.contains("дожд") || d.contains("rain"))       return "🌧";
        if (d.contains("снег") || d.contains("snow"))       return "❄️";
        if (d.contains("туман") || d.contains("mist"))      return "🌫";
        if (d.contains("облач") || d.contains("cloud"))     return "☁️";
        if (d.contains("пасмур"))                           return "🌥";
        if (d.contains("ясн") || d.contains("clear"))      return "☀️";
        if (d.contains("морос") || d.contains("drizzle"))  return "🌦";
        return "🌡";
    }

    static class CityViewHolder extends RecyclerView.ViewHolder {
        TextView    tvCityName;
        TextView    tvTemperature;
        TextView    tvDescription;
        TextView    tvDetails;
        TextView    tvWeatherIcon;
        ImageButton btnDelete;

        CityViewHolder(View itemView) {
            super(itemView);
            tvCityName    = itemView.findViewById(R.id.tvCityName);
            tvTemperature = itemView.findViewById(R.id.tvTemperature);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDetails     = itemView.findViewById(R.id.tvDetails);
            tvWeatherIcon = itemView.findViewById(R.id.tvWeatherIcon);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
        }
    }
}