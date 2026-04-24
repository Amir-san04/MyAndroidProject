package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class TextFormatActivity extends AppCompatActivity {

    TextView tvSample;
    String currentColor = "black";
    String currentAlign = "center";

    ActivityResultLauncher<Intent> colorLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    currentColor = result.getData().getStringExtra("color");
                    applyFormat();
                }
            }
    );

    ActivityResultLauncher<Intent> alignLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    currentAlign = result.getData().getStringExtra("align");
                    applyFormat();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(0xFFF6F0FF);

        tvSample = new TextView(this);
        tvSample.setText("Пример текста");
        tvSample.setTextSize(28);
        tvSample.setTextColor(0xFF000000);
        tvSample.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tvParams.bottomMargin = 64;
        tvSample.setLayoutParams(tvParams);
        layout.addView(tvSample);

        Button btnColor = new Button(this);
        btnColor.setText("Выбрать цвет");
        btnColor.setTextColor(0xFFFFFFFF);
        btnColor.setBackgroundColor(0xFF6750A4);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        btnParams.bottomMargin = 16;
        btnColor.setLayoutParams(btnParams);
        btnColor.setOnClickListener(v ->
                colorLauncher.launch(new Intent(this, ColorActivity.class)));
        layout.addView(btnColor);

        Button btnAlign = new Button(this);
        btnAlign.setText("Выбрать выравнивание");
        btnAlign.setTextColor(0xFF6750A4);
        btnAlign.setBackgroundColor(0xFFEADDFF);
        LinearLayout.LayoutParams btnAlignParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        btnAlign.setLayoutParams(btnAlignParams);
        btnAlign.setOnClickListener(v ->
                alignLauncher.launch(new Intent(this, AlignActivity.class)));
        layout.addView(btnAlign);

        setContentView(layout);
        applyFormat();
    }

    private void applyFormat() {
        // Цвет
        switch (currentColor) {
            case "purple": tvSample.setTextColor(0xFF6750A4); break;
            case "red":    tvSample.setTextColor(0xFFE53935); break;
            case "green":  tvSample.setTextColor(0xFF43A047); break;
            case "blue":   tvSample.setTextColor(0xFF1E88E5); break;
            default:       tvSample.setTextColor(0xFF000000); break;
        }
        // Выравнивание
        switch (currentAlign) {
            case "left":   tvSample.setGravity(Gravity.START); break;
            case "right":  tvSample.setGravity(Gravity.END);   break;
            default:       tvSample.setGravity(Gravity.CENTER); break;
        }
    }
}