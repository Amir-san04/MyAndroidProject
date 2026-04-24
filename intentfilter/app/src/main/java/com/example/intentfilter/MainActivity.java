package com.example.intentfilter;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    // ===== Все экраны =====
    View layoutFilters, layoutExtras, layoutResult, layoutBrowser, layoutCamera, layoutNameInput;
    View previousScreen;

    // ===== Экран 1: Заметки =====
    EditText etNoteText;
    Button btnPickDate, btnPickTime, btnSaveNote;
    TextView tvSelectedDateTime;
    RecyclerView rvNotes;
    NoteAdapter noteAdapter;
    List<Note> noteList;
    String selectedDate = "";
    String selectedTime = "";
    AppDatabase db;

    // ===== Экран 2: Список =====
    EditText etListItemText;
    SeekBar seekFontSize;
    TextView tvFontSizeValue, tvSelectedColor;
    Button btnAddListItem;
    RecyclerView rvListItems;
    ListItemAdapter listItemAdapter;
    List<ListItem> listItemList;
    int selectedColor = 0xFF212121;
    String selectedColorName = "Чёрный";

    // ===== Экран 3: Результат =====
    Button btnGetName;
    TextView tvReturnedName;
    EditText etNameInput;
    Button btnNameOk, btnNameCancel;

    // ===== Экран 4: Браузер =====
    EditText etUrl;
    Button btnOpenBrowser;

    // ===== Экран 5: Камера =====
    Button btnOpenCamera;
    ImageView ivPhoto;
    TextView tvCameraHint;

    // ===== Лаунчер камеры =====
    ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap photo = (Bitmap) extras.get("data");
                        ivPhoto.setImageBitmap(photo);
                        ivPhoto.setVisibility(View.VISIBLE);
                        tvCameraHint.setVisibility(View.GONE);
                    }
                }
            }
    );

    ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Разрешение на камеру отклонено", Toast.LENGTH_LONG).show();
                    tvCameraHint.setText("⚠️ Нет разрешения.\nНастройки → Приложения → IntentFilter → Разрешения");
                    tvCameraHint.setVisibility(View.VISIBLE);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        // Находим все экраны
        layoutFilters   = findViewById(R.id.layoutFilters);
        layoutExtras    = findViewById(R.id.layoutExtras);
        layoutResult    = findViewById(R.id.layoutResult);
        layoutBrowser   = findViewById(R.id.layoutBrowser);
        layoutCamera    = findViewById(R.id.layoutCamera);
        layoutNameInput = findViewById(R.id.layoutNameInput);

        setupNotesScreen();
        setupListScreen();
        setupResultScreen();
        setupBrowserScreen();
        setupCameraScreen();

        // Нижняя навигация
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        showScreen(layoutFilters);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if      (id == R.id.menu_filters) { showScreen(layoutFilters); return true; }
            else if (id == R.id.menu_extras)  { showScreen(layoutExtras);  return true; }
            else if (id == R.id.menu_result)  { showScreen(layoutResult);  return true; }
            else if (id == R.id.menu_browser) { showScreen(layoutBrowser); return true; }
            else if (id == R.id.menu_camera)  { showScreen(layoutCamera);  return true; }
            return false;
        });
    }

    // ==================== ЭКРАН 1: ЗАМЕТКИ ====================
    private void setupNotesScreen() {
        etNoteText         = findViewById(R.id.etNoteText);
        btnPickDate        = findViewById(R.id.btnPickDate);
        btnPickTime        = findViewById(R.id.btnPickTime);
        btnSaveNote        = findViewById(R.id.btnSaveNote);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);
        rvNotes            = findViewById(R.id.rvNotes);

        noteList = db.noteDao().getAll();
        noteAdapter = new NoteAdapter(noteList);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        rvNotes.setAdapter(noteAdapter);

        btnPickDate.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(this,
                    (view, year, month, day) -> {
                        selectedDate = String.format("%02d.%02d.%04d", day, month + 1, year);
                        updateDateTimeLabel();
                    },
                    cal.get(java.util.Calendar.YEAR),
                    cal.get(java.util.Calendar.MONTH),
                    cal.get(java.util.Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnPickTime.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            new android.app.TimePickerDialog(this,
                    (view, hour, minute) -> {
                        selectedTime = String.format("%02d:%02d", hour, minute);
                        updateDateTimeLabel();
                    },
                    cal.get(java.util.Calendar.HOUR_OF_DAY),
                    cal.get(java.util.Calendar.MINUTE),
                    true
            ).show();
        });

        btnSaveNote.setOnClickListener(v -> {
            String text = etNoteText.getText().toString().trim();
            if (text.isEmpty()) {
                etNoteText.setError("Введите текст заметки!");
                return;
            }
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Выберите дату!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Выберите время!", Toast.LENGTH_SHORT).show();
                return;
            }

            Note note = new Note();
            note.text = text;
            note.date = selectedDate;
            note.time = selectedTime;
            db.noteDao().insert(note);

            noteList.clear();
            noteList.addAll(db.noteDao().getAll());
            noteAdapter.notifyDataSetChanged();

            etNoteText.setText("");
            selectedDate = "";
            selectedTime = "";
            tvSelectedDateTime.setText("Дата и время не выбраны");
            Toast.makeText(this, "Заметка сохранена!", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateDateTimeLabel() {
        String d = selectedDate.isEmpty() ? "не выбрана" : selectedDate;
        String t = selectedTime.isEmpty() ? "не выбрано" : selectedTime;
        tvSelectedDateTime.setText("📅 " + d + "   🕐 " + t);
    }

    // ==================== ЭКРАН 2: СПИСОК ====================
    private void setupListScreen() {
        etListItemText  = findViewById(R.id.etListItemText);
        seekFontSize    = findViewById(R.id.seekFontSize);
        tvFontSizeValue = findViewById(R.id.tvFontSizeValue);
        tvSelectedColor = findViewById(R.id.tvSelectedColor);
        btnAddListItem  = findViewById(R.id.btnAddListItem);
        rvListItems     = findViewById(R.id.rvListItems);

        listItemList = db.listItemDao().getAll();
        listItemAdapter = new ListItemAdapter(listItemList);
        rvListItems.setLayoutManager(new LinearLayoutManager(this));
        rvListItems.setAdapter(listItemAdapter);

        seekFontSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int size = progress + 12;
                tvFontSizeValue.setText(size + "sp");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        setupColorButton(R.id.colorRed,    0xFFE53935, "Красный");
        setupColorButton(R.id.colorBlue,   0xFF1E88E5, "Синий");
        setupColorButton(R.id.colorGreen,  0xFF43A047, "Зелёный");
        setupColorButton(R.id.colorYellow, 0xFFFDD835, "Жёлтый");
        setupColorButton(R.id.colorBlack,  0xFF212121, "Чёрный");
        setupColorButton(R.id.colorPurple, 0xFF9C27B0, "Фиолетовый");
        setupColorButton(R.id.colorOrange, 0xFFFF6F00, "Оранжевый");

        btnAddListItem.setOnClickListener(v -> {
            String text = etListItemText.getText().toString().trim();
            if (text.isEmpty()) {
                etListItemText.setError("Введите текст!");
                return;
            }
            int fontSize = seekFontSize.getProgress() + 12;

            ListItem item = new ListItem();
            item.text     = text;
            item.color    = selectedColor;
            item.fontSize = fontSize;
            db.listItemDao().insert(item);

            listItemList.clear();
            listItemList.addAll(db.listItemDao().getAll());
            listItemAdapter.notifyDataSetChanged();

            etListItemText.setText("");
            Toast.makeText(this, "Элемент добавлен!", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupColorButton(int viewId, int color, String name) {
        findViewById(viewId).setOnClickListener(v -> {
            selectedColor = color;
            selectedColorName = name;
            tvSelectedColor.setText("● Выбран: " + name);
            tvSelectedColor.setTextColor(color);
        });
    }

    // ==================== ЭКРАН 3: РЕЗУЛЬТАТ ====================
    private void setupResultScreen() {
        btnGetName     = findViewById(R.id.btnGetName);
        tvReturnedName = findViewById(R.id.tvReturnedName);
        etNameInput    = findViewById(R.id.etNameInput);
        btnNameOk      = findViewById(R.id.btnNameOk);
        btnNameCancel  = findViewById(R.id.btnNameCancel);

        btnGetName.setOnClickListener(v -> {
            previousScreen = layoutResult;
            showScreen(layoutNameInput);
            findViewById(R.id.bottomNav).setVisibility(View.GONE);
        });

        btnNameOk.setOnClickListener(v -> {
            String name = etNameInput.getText().toString().trim();
            if (name.isEmpty()) { etNameInput.setError("Введите имя!"); return; }
            tvReturnedName.setText("Введённое имя: " + name);
            etNameInput.setText("");
            closeNameScreen();
        });

        btnNameCancel.setOnClickListener(v -> closeNameScreen());
    }

    // ==================== ЭКРАН 4: БРАУЗЕР ====================
    private void setupBrowserScreen() {
        etUrl          = findViewById(R.id.etUrl);
        btnOpenBrowser = findViewById(R.id.btnOpenBrowser);
        btnOpenBrowser.setOnClickListener(v -> {
            String url = etUrl.getText().toString().trim();
            if (url.isEmpty()) { etUrl.setError("Введите адрес!"); return; }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        });
    }

    // ==================== ЭКРАН 5: КАМЕРА ====================
    private void setupCameraScreen() {
        btnOpenCamera = findViewById(R.id.btnOpenCamera);
        ivPhoto       = findViewById(R.id.ivPhoto);
        tvCameraHint  = findViewById(R.id.tvCameraHint);
        btnOpenCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ ====================
    private void closeNameScreen() {
        findViewById(R.id.bottomNav).setVisibility(View.VISIBLE);
        showScreen(previousScreen != null ? previousScreen : layoutResult);
    }

    private void showScreen(View screen) {
        layoutFilters.setVisibility(View.GONE);
        layoutExtras.setVisibility(View.GONE);
        layoutResult.setVisibility(View.GONE);
        layoutBrowser.setVisibility(View.GONE);
        layoutCamera.setVisibility(View.GONE);
        layoutNameInput.setVisibility(View.GONE);
        screen.setVisibility(View.VISIBLE);
    }

    private void launchCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(cameraIntent);
        } catch (ActivityNotFoundException e) {
            tvCameraHint.setText("Камера недоступна на этом устройстве");
            tvCameraHint.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onBackPressed() {
        if (layoutNameInput.getVisibility() == View.VISIBLE) {
            closeNameScreen();
        } else {
            super.onBackPressed();
        }
    }
}