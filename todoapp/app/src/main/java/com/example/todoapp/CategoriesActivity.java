package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class CategoriesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        List<String> categories = Arrays.asList(
                "📚 Учёба", "💼 Работа", "🏠 Личное",
                "🛒 Покупки", "🏋️ Спорт", "📖 Чтение"
        );

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new CategoryAdapter(categories, category -> {
            Intent intent = new Intent(this, CategoryActivity.class);
            intent.putExtra("category", category);
            startActivity(intent);
        }));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    // ===== OPTIONS MENU =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.setGroupVisible(R.id.group_extra, true);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Мой список дел!");
            startActivity(Intent.createChooser(shareIntent, "Поделиться через"));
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
}