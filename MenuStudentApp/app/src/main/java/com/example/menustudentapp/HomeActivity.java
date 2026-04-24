package com.example.menustudentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private ListView filesListView;
    private ArrayList<String> fileNames;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        filesListView = findViewById(R.id.filesListView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        loadFiles();

        // Создать новый документ
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, EditorActivity.class);
            startActivity(intent);
        });

        // Открыть существующий
        filesListView.setOnItemClickListener((parent, view, position, id) -> {
            String fileName = fileNames.get(position);
            Intent intent = new Intent(HomeActivity.this, EditorActivity.class);
            intent.putExtra("FILE_NAME", fileName);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }

    private void loadFiles() {
        fileNames = new ArrayList<>();
        File directory = getFilesDir();
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".txt")) {
                    fileNames.add(file.getName());
                }
            }
        }
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, fileNames);
        filesListView.setAdapter(adapter);
    }
}