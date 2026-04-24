package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class AddCityActivity extends AppCompatActivity {

    private EditText   etCityName;
    private Button     btnCheck;
    private Button     btnAdd;
    private ProgressBar progressBar;
    private TextView   tvResult;

    private String verifiedCityName = null; // имя города после проверки API

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_city);

        etCityName  = findViewById(R.id.etCityName);
        btnCheck    = findViewById(R.id.btnCheck);
        btnAdd      = findViewById(R.id.btnAdd);
        progressBar = findViewById(R.id.progressBar);
        tvResult    = findViewById(R.id.tvResult);

        // Проверяем город через API перед добавлением
        btnCheck.setOnClickListener(v -> {
            String input = etCityName.getText().toString().trim();
            if (input.isEmpty()) {
                tvResult.setText("Введите название города");
                tvResult.setTextColor(0xFFC62828);
                tvResult.setVisibility(View.VISIBLE);
                return;
            }
            checkCity(input);
        });

        // Добавляем уже проверенный город
        btnAdd.setOnClickListener(v -> {
            if (verifiedCityName != null) {
                Intent result = new Intent();
                result.putExtra("city_name", verifiedCityName);
                setResult(RESULT_OK, result);
                finish();
            }
        });
    }

    /** Проверяет существование города через API */
    private void checkCity(String city) {
        String url = String.format(
                "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&lang=ru",
                city, MainActivity.API_KEY);

        progressBar.setVisibility(View.VISIBLE);
        btnCheck.setEnabled(false);
        btnAdd.setVisibility(View.GONE);
        tvResult.setVisibility(View.GONE);
        verifiedCityName = null;

        new AsyncTask<String, Void, String>() {
            @Override
            protected String doInBackground(String... params) {
                try {
                    URL reqUrl = new URL(params[0]);
                    HttpURLConnection conn = (HttpURLConnection) reqUrl.openConnection();
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);
                    conn.connect();

                    int code = conn.getResponseCode();
                    if (code == 200) {
                        BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();
                        conn.disconnect();
                        return "OK:" + sb.toString();
                    } else if (code == 401) return "ERROR:Неверный API ключ";
                    else if (code == 404)  return "ERROR:Город не найден. Проверьте название";
                    else                   return "ERROR:Ошибка сервера " + code;
                } catch (java.net.UnknownHostException e) { return "ERROR:Нет подключения к интернету"; }
                catch (Exception e)                       { return "ERROR:" + e.getMessage(); }
            }

            @Override
            protected void onPostExecute(String response) {
                progressBar.setVisibility(View.GONE);
                btnCheck.setEnabled(true);

                if (response.startsWith("ERROR:")) {
                    tvResult.setText("❌ " + response.replace("ERROR:", ""));
                    tvResult.setTextColor(0xFFC62828);
                    tvResult.setVisibility(View.VISIBLE);
                    btnAdd.setVisibility(View.GONE);
                } else {
                    try {
                        String json     = response.replace("OK:", "");
                        JSONObject obj  = new JSONObject(json);
                        double temp     = obj.getJSONObject("main").getDouble("temp");
                        String desc     = obj.getJSONArray("weather")
                                .getJSONObject(0).getString("description");
                        String realName = obj.getString("name"); // имя из API (правильное)

                        if (!desc.isEmpty())
                            desc = desc.substring(0,1).toUpperCase() + desc.substring(1);

                        verifiedCityName = realName;

                        tvResult.setText(
                                "✅ " + realName + "\n" +
                                        String.format("%.1f°C", temp) + "  •  " + desc
                        );
                        tvResult.setTextColor(0xFF1B5E20);
                        tvResult.setVisibility(View.VISIBLE);
                        btnAdd.setVisibility(View.VISIBLE);
                    } catch (Exception e) {
                        tvResult.setText("Ошибка обработки ответа");
                        tvResult.setTextColor(0xFFC62828);
                        tvResult.setVisibility(View.VISIBLE);
                    }
                }
            }
        }.execute(url);
    }
}