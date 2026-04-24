package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class InfoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setGravity(Gravity.CENTER);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(0xFFF6F0FF);

        Intent intent = getIntent();
        String action = intent.getAction();
        String lname  = intent.getStringExtra("lname");

        String displayValue;
        String label;

        if ("com.example.intent.action.showtime".equals(action)) {
            label = "🕐 Время";
            displayValue = intent.getStringExtra("selected_time");
            if (displayValue == null) {
                displayValue = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            }
        } else {
            label = "📅 Дата";
            displayValue = intent.getStringExtra("selected_date");
            if (displayValue == null) {
                displayValue = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
            }
        }

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(18);
        tvLabel.setTextColor(0xFF79747E);
        tvLabel.setGravity(Gravity.CENTER);
        layout.addView(tvLabel);

        TextView tvValue = new TextView(this);
        tvValue.setText(displayValue);
        tvValue.setTextSize(48);
        tvValue.setTextColor(0xFF6750A4);
        tvValue.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        layout.addView(tvValue);

        if (lname != null && !lname.isEmpty()) {
            TextView tvName = new TextView(this);
            tvName.setText("Фамилия: " + lname);
            tvName.setTextSize(20);
            tvName.setTextColor(0xFF1C1B1F);
            tvName.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            p.topMargin = 32;
            tvName.setLayoutParams(p);
            layout.addView(tvName);
        }

        setContentView(layout);
    }
}