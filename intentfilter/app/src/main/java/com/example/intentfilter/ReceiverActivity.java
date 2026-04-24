package com.example.intentfilter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * ЗАДАНИЕ 2 — отвечает на системное действие android.intent.action.SEND (text/plain).
 * Чтобы проверить: откройте браузер или заметки → выделите текст → «Поделиться» →
 * выберите это приложение в списке.
 */
public class ReceiverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_receiver);

        Intent intent = getIntent();
        String action = intent.getAction();
        String type   = intent.getType();

        TextView tvReceived = findViewById(R.id.tvReceived);
        TextView tvAction   = findViewById(R.id.tvReceiverAction);

        if (Intent.ACTION_SEND.equals(action) && "text/plain".equals(type)) {
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (sharedText != null) {
                tvReceived.setText(sharedText);
            } else {
                tvReceived.setText("(пустой текст)");
            }
        } else {
            tvReceived.setText("(получен неизвестный тип данных)");
        }

        tvAction.setText("Action: " + action + "\nType: " + type);

        findViewById(R.id.btnBackReceiver).setOnClickListener(v -> finish());
    }
}