package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AlignActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(0xFFF6F0FF);

        TextView title = new TextView(this);
        title.setText("Выберите выравнивание");
        title.setTextSize(24);
        title.setTextColor(0xFF1C1B1F);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = 48;
        title.setLayoutParams(titleParams);
        layout.addView(title);

        String[] alignNames = {"⬅ Влево", "▶ По центру", "➡ Вправо"};
        String[] alignValues = {"left", "center", "right"};

        for (int i = 0; i < alignNames.length; i++) {
            Button btn = new Button(this);
            btn.setText(alignNames[i]);
            btn.setTextColor(0xFFFFFFFF);
            btn.setBackgroundColor(0xFF6750A4);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 130);
            params.bottomMargin = 16;
            btn.setLayoutParams(params);

            final String alignValue = alignValues[i];
            btn.setOnClickListener(v -> {
                Intent result = new Intent();
                result.putExtra("align", alignValue);
                setResult(RESULT_OK, result);
                finish();
            });
            layout.addView(btn);
        }

        setContentView(layout);
    }
}