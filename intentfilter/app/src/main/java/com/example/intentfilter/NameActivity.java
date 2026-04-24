package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class NameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        TextView label = new TextView(this);
        label.setText("Введите имя");
        label.setTextSize(22);
        label.setTextColor(0xFF1C1B1F);
        label.setGravity(Gravity.CENTER);

        EditText etName = new EditText(this);
        etName.setHint("Ваше имя...");
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        params.topMargin = 40;
        etName.setLayoutParams(params);

        Button btnOk = new Button(this);
        btnOk.setText("OK");
        btnOk.setTextColor(0xFFFFFFFF);
        btnOk.setBackgroundColor(0xFF6750A4);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        btnParams.topMargin = 40;
        btnOk.setLayoutParams(btnParams);

        btnOk.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) { etName.setError("Введите имя!"); return; }
            Intent result = new Intent();
            result.putExtra("name", name);
            setResult(RESULT_OK, result);
            finish();
        });

        layout.addView(label);
        layout.addView(etName);
        layout.addView(btnOk);
        setContentView(layout);
    }
}