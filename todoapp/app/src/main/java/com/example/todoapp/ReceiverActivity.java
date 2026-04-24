package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Реагирует на системное действие ACTION_SEND (text/plain).
 * Проверка: выделите текст в браузере → Поделиться → выберите это приложение.
 */
public class ReceiverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);

        Intent intent = getIntent();

        TextView tvText   = findViewById(R.id.tvReceivedText);
        TextView tvAction = findViewById(R.id.tvAction);

        if (Intent.ACTION_SEND.equals(intent.getAction())
                && "text/plain".equals(intent.getType())) {
            String text = intent.getStringExtra(Intent.EXTRA_TEXT);
            tvText.setText(text != null ? text : "(пустой текст)");
        } else {
            tvText.setText("(неизвестный тип)");
        }

        tvAction.setText("Action: " + intent.getAction()
                + "\nType: " + intent.getType());

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}