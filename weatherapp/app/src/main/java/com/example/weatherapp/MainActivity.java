package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    public static final String API_KEY = "605587ef9ccdfa579ff038a31037ab6c";
    private static final String BASE_URL =
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&lang=ru";
    private static final String PREFS_NAME = "WeatherPrefs";
    private static final String KEY_LAST_CITY = "LastCity";

    private EditText etCitySearch;
    private ImageView ivSearchIcon;
    private ImageView ivBackground;
    private TextView tvMainCityName;
    private TextView tvMainWeatherIcon;
    private TextView tvMainTemperature;
    private ProgressBar loadingProgress;
    private TextView tvStatus;
    private LinearLayout weatherDisplay;

    private int[] backgroundIds = {
            R.drawable.my_bg1,
            R.drawable.my_bg2,
            R.drawable.my_bg3,
            R.drawable.my_bg4
    };
    private int currentBackgroundIndex = 0;
    private Handler backgroundHandler = new Handler();
    private Runnable backgroundRunnable = new Runnable() {
        @Override
        public void run() {
            changeBackground();
            backgroundHandler.postDelayed(this, 10000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCitySearch = findViewById(R.id.etCitySearch);
        ivSearchIcon = findViewById(R.id.ivSearchIcon);
        ivBackground = findViewById(R.id.ivBackground);
        tvMainCityName = findViewById(R.id.tvMainCityName);
        tvMainWeatherIcon = findViewById(R.id.tvMainWeatherIcon);
        tvMainTemperature = findViewById(R.id.tvMainTemperature);
        loadingProgress = findViewById(R.id.loadingProgress);
        tvStatus = findViewById(R.id.tvStatus);
        weatherDisplay = findViewById(R.id.weatherDisplay);

        ivSearchIcon.setOnClickListener(v -> performSearch());

        etCitySearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch();
                return true;
            }
            return false;
        });

        // Клик по экрану (по блоку с погодой) для перехода внутрь
        weatherDisplay.setOnClickListener(v -> {
            String city = tvMainCityName.getText().toString();
            if (!city.equals("City") && !city.isEmpty()) {
                navigateToDetails(city);
            }
        });

        ivBackground.setImageResource(backgroundIds[0]);
        backgroundHandler.postDelayed(backgroundRunnable, 10000);

        loadLastCity();
    }

    private void navigateToDetails(String cityName) {
        Intent intent = new Intent(MainActivity.this, CityDetailActivity.class);
        intent.putExtra("city_name", cityName);
        startActivity(intent);
    }

    private void changeBackground() {
        currentBackgroundIndex = (currentBackgroundIndex + 1) % backgroundIds.length;
        ivBackground.animate()
                .alpha(0f)
                .setDuration(1000)
                .withEndAction(() -> {
                    ivBackground.setImageResource(backgroundIds[currentBackgroundIndex]);
                    ivBackground.animate()
                            .alpha(1f)
                            .setDuration(1000)
                            .start();
                }).start();
    }

    private void saveLastCity(String city) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_LAST_CITY, city).apply();
    }

    private void loadLastCity() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String lastCity = prefs.getString(KEY_LAST_CITY, "Almaty");
        fetchWeather(lastCity, false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        backgroundHandler.removeCallbacks(backgroundRunnable);
    }

    private void performSearch() {
        String city = etCitySearch.getText().toString().trim();
        if (!city.isEmpty()) {
            fetchWeather(city, true);
        } else {
            Toast.makeText(this, "Введите название города", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchWeather(String cityName, boolean shouldNavigate) {
        String url = String.format(BASE_URL, cityName, API_KEY);

        new AsyncTask<String, Void, String>() {
            @Override
            protected void onPreExecute() {
                loadingProgress.setVisibility(View.VISIBLE);
                if (tvStatus != null) tvStatus.setVisibility(View.GONE);
                weatherDisplay.setVisibility(View.INVISIBLE); // Скрываем на время загрузки
            }

            @Override
            protected String doInBackground(String... params) {
                try {
                    URL reqUrl = new URL(params[0]);
                    HttpURLConnection conn = (HttpURLConnection) reqUrl.openConnection();
                    if (conn.getResponseCode() == 200) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        return sb.toString();
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return null;
            }

            @Override
            protected void onPostExecute(String response) {
                loadingProgress.setVisibility(View.GONE);
                if (response != null) {
                    try {
                        JSONObject json = new JSONObject(response);
                        String name = json.getString("name");
                        JSONObject main = json.getJSONObject("main");
                        double temp = main.getDouble("temp");
                        String iconCode = json.getJSONArray("weather").getJSONObject(0).getString("icon");
                        
                        tvMainCityName.setText(name);
                        tvMainTemperature.setText(String.format("%.1f°C", temp));
                        tvMainWeatherIcon.setText(getWeatherEmoji(iconCode));
                        weatherDisplay.setVisibility(View.VISIBLE);
                        
                        saveLastCity(name);

                        if (shouldNavigate) {
                            navigateToDetails(name);
                        }
                        
                    } catch (Exception e) {
                        if (tvStatus != null) {
                            tvStatus.setText("Ошибка данных");
                            tvStatus.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    if (tvStatus != null) {
                        tvStatus.setText("Город не найден");
                        tvStatus.setVisibility(View.VISIBLE);
                    }
                }
            }
        }.execute(url);
    }

    private String getWeatherEmoji(String iconCode) {
        switch (iconCode) {
            case "01d": return "☀️"; case "01n": return "🌙";
            case "02d": case "02n": return "⛅";
            case "03d": case "03n": case "04d": case "04n": return "☁️";
            case "09d": case "09n": case "10d": case "10n": return "🌧️";
            case "11d": case "11n": return "⛈️";
            case "13d": case "13n": return "❄️";
            case "50d": case "50n": return "🌫️";
            default: return "🌡️";
        }
    }
}
