package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Кнопка "Мои заметки"
        findViewById(R.id.btnGoToNotes).setOnClickListener(v ->
                startActivity(new Intent(this, CategoriesActivity.class)));

        // Кнопка поделиться
        findViewById(R.id.btnShare).setOnClickListener(v -> shareApp());

        // Кнопка редактора изображений
        findViewById(R.id.btnEditor).setOnClickListener(v ->
                startActivity(new Intent(this, ImageEditActivity.class)));

        // Кнопка данных студента  ← новое
        findViewById(R.id.btnStudent).setOnClickListener(v ->
                startActivity(new Intent(this, StudentActivity.class)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_share) {
            shareApp();
        } else if (id == R.id.menu_image_editor) {
            startActivity(new Intent(this, ImageEditActivity.class));
        } else if (id == R.id.menu_save) {
            Toast.makeText(this, "Сохранить", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_copy) {
            Toast.makeText(this, "Копировать", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_paste) {
            Toast.makeText(this, "Вставить", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_cut) {
            Toast.makeText(this, "Вырезать", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_save_as) {
            Toast.makeText(this, "Сохранить как", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_exit) {
            finishAffinity();
        }

        return super.onOptionsItemSelected(item);
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Мой список дел!");
        startActivity(Intent.createChooser(shareIntent, "Поделиться через"));
    }
}