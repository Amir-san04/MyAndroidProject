package com.example.weatherapp;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CityDetailActivity extends AppCompatActivity {

    private TextView tvCityName, tvTemp, tvDesc, tvHighLow;
    private TextView tvFeelsLike, tvHumidity, tvWind;
    private LinearLayout forecastContainer;
    private ImageView ivBackground;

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
        setContentView(R.layout.activity_detail);

        tvCityName = findViewById(R.id.tvDetailCityName);
        tvTemp = findViewById(R.id.tvDetailTemp);
        tvDesc = findViewById(R.id.tvDetailDesc);
        tvHighLow = findViewById(R.id.tvDetailHighLow);
        tvFeelsLike = findViewById(R.id.tvDetailFeelsLike);
        tvHumidity = findViewById(R.id.tvDetailHumidity);
        tvWind = findViewById(R.id.tvDetailWind);
        forecastContainer = findViewById(R.id.forecastContainer);
        ivBackground = findViewById(R.id.ivDetailBackground);

        ivBackground.setImageResource(backgroundIds[0]);
        backgroundHandler.postDelayed(backgroundRunnable, 10000);

        String cityName = getIntent().getStringExtra("city_name");
        if (cityName != null) {
            tvCityName.setText(cityName);
            fetchDetailWeather(cityName);
        }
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        backgroundHandler.removeCallbacks(backgroundRunnable);
    }

    private void fetchDetailWeather(String cityName) {
        String url = String.format("https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&lang=ru",
                cityName, MainActivity.API_KEY);

        new AsyncTask<String, Void, String>() {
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
                if (response != null) {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject main = json.getJSONObject("main");
                        JSONObject wind = json.getJSONObject("wind");
                        
                        double temp = main.getDouble("temp");
                        double tempMin = main.getDouble("temp_min");
                        double tempMax = main.getDouble("temp_max");
                        double feelsLike = main.getDouble("feels_like");
                        int humidity = main.getInt("humidity");
                        double windSpeed = wind.getDouble("speed");
                        
                        String desc = json.getJSONArray("weather").getJSONObject(0).getString("description");

                        tvTemp.setText(Math.round(temp) + "°");
                        tvDesc.setText(desc.substring(0, 1).toUpperCase() + desc.substring(1));
                        tvHighLow.setText(String.format("↑ %d° / ↓ %d°", Math.round(tempMax), Math.round(tempMin)));
                        
                        tvFeelsLike.setText(Math.round(feelsLike) + "°");
                        tvHumidity.setText(humidity + "%");
                        tvWind.setText(windSpeed + " м/с");

                        addDummyForecast();
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
        }.execute(url);
    }

    private void addDummyForecast() {
        forecastContainer.removeAllViews();
        String[] days = {"Завтра", "ПТ", "СБ", "ВС", "ПН", "ВТ", "СР"};
        for (String day : days) {
            View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_1, null);
            TextView text = view.findViewById(android.R.id.text1);
            text.setText(day + "          ⛅          22°  12°");
            text.setTextColor(0xFFFFFFFF);
            forecastContainer.addView(view);
        }
    }
}