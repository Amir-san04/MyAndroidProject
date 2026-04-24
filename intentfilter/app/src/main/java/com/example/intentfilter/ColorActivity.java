package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ColorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(0xFFF6F0FF);

        TextView title = new TextView(this);
        title.setText("Выберите цвет");
        title.setTextSize(24);
        title.setTextColor(0xFF1C1B1F);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = 48;
        title.setLayoutParams(titleParams);
        layout.addView(title);

        int[][] colors = {
                {0xFF6750A4, 0xFFFFFFFF},  // фиолетовый
                {0xFFE53935, 0xFFFFFFFF},  // красный
                {0xFF43A047, 0xFFFFFFFF},  // зелёный
                {0xFF1E88E5, 0xFFFFFFFF},  // синий
                {0xFF000000, 0xFFFFFFFF},  // чёрный
        };
        String[] colorNames = {"Фиолетовый", "Красный", "Зелёный", "Синий", "Чёрный"};
        String[] colorValues = {"purple", "red", "green", "blue", "black"};

        for (int i = 0; i < colorNames.length; i++) {
            Button btn = new Button(this);
            btn.setText(colorNames[i]);
            btn.setTextColor(colors[i][1]);
            btn.setBackgroundColor(colors[i][0]);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 130);
            params.bottomMargin = 16;
            btn.setLayoutParams(params);

            final String colorValue = colorValues[i];
            btn.setOnClickListener(v -> {
                Intent result = new Intent();
                result.putExtra("color", colorValue);
                setResult(RESULT_OK, result);
                finish();
            });
            layout.addView(btn);
        }

        setContentView(layout);
    }
}