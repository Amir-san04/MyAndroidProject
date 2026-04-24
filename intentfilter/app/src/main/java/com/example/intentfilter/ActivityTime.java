package com.example.intentfilter;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ActivityTime extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setGravity(Gravity.CENTER);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFFF6F0FF);

        // Берём выбранное время, если есть — показываем его, иначе текущее
        String time = getIntent().getStringExtra("selected_time");
        if (time == null) {
            time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        }

        TextView label = new TextView(this);
        label.setText("🕐 Время");
        label.setTextSize(18);
        label.setTextColor(0xFF79747E);
        label.setGravity(Gravity.CENTER);
        layout.addView(label);

        TextView tv = new TextView(this);
        tv.setText(time);
        tv.setTextSize(64);
        tv.setTextColor(0xFF6750A4);
        tv.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        layout.addView(tv);

        setContentView(layout);
    }
}