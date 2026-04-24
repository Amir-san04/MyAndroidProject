package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DeleteConfirmActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_confirm);

        String taskTitle = getIntent().getStringExtra("task_title");
        int    taskId    = getIntent().getIntExtra("task_id", -1);

        TextView tvMessage = findViewById(R.id.tvDeleteMessage);
        tvMessage.setText("Удалить заметку?\n\n\"" + taskTitle + "\"");

        // Подтвердить удаление — возвращаем RESULT_OK
        findViewById(R.id.btnConfirmDelete).setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("task_id", taskId);
            setResult(RESULT_OK, result);
            finish();
        });

        // Отмена — возвращаем RESULT_CANCELED
        findViewById(R.id.btnCancelDelete).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}