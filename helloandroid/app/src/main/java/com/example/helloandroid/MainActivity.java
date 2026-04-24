package com.example.helloandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemClickListener {

    private TextView mainTextView;
    private EditText mainEditText;
    private Button mainButton, okBtn, cncBtn;
    private ListView mainListView;
    private ArrayAdapter<String> mArrayAdapter;
    private final ArrayList<String> mNameList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация всех элементов
        mainTextView = findViewById(R.id.main_textview);
        mainEditText = findViewById(R.id.main_edittext);
        mainButton = findViewById(R.id.main_button);
        okBtn = findViewById(R.id.ok_btn);
        cncBtn = findViewById(R.id.cnc_btn);
        mainListView = findViewById(R.id.main_listview);

        // Настройка списка
        mArrayAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                mNameList);
        mainListView.setAdapter(mArrayAdapter);

        // Назначаем обработчики
        mainButton.setOnClickListener(this);
        okBtn.setOnClickListener(this);
        cncBtn.setOnClickListener(this);
        mainListView.setOnItemClickListener(this);

        // Удаление элемента (Долгое нажатие)
        mainListView.setOnItemLongClickListener((parent, view, position, id) -> {
            String removedItem = mNameList.get(position);
            mNameList.remove(position);
            mArrayAdapter.notifyDataSetChanged();
            Toast.makeText(MainActivity.this, "Удалено: " + removedItem, Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.main_button) {
            String input = mainEditText.getText().toString().trim();
            if (!input.isEmpty()) {
                // 1. Нормализация (ivan/IVAN -> Ivan)
                String normalized = input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();

                // 2. Проверка на дубликат
                if (!mNameList.contains(normalized)) {
                    mNameList.add(normalized);
                    Collections.sort(mNameList); // 3. Сортировка
                    mArrayAdapter.notifyDataSetChanged();
                    mainTextView.setText(getString(R.string.learning_text, normalized));
                } else {
                    Toast.makeText(this, "Такое имя уже есть!", Toast.LENGTH_SHORT).show();
                }
                mainEditText.setText("");
            }
        }
        else if (id == R.id.ok_btn) {
            mainTextView.setText(R.string.ok_pressed);
            Toast.makeText(this, R.string.ok_pressed, Toast.LENGTH_SHORT).show();
        }
        else if (id == R.id.cnc_btn) {
            mainTextView.setText(R.string.cancel_pressed);
            Toast.makeText(this, R.string.cancel_pressed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        String selected = mNameList.get(position);
        mainTextView.setText(getString(R.string.learning_text, selected));
    }
}