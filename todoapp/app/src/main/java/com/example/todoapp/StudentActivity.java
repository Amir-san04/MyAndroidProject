package com.example.todoapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class StudentActivity extends AppCompatActivity {

    EditText  etName;
    Spinner   spinnerGroup;
    SeekBar   seekAge;
    TextView  tvAgeValue;
    EditText  etBirthDate;
    Button    btnSave, btnLoad, btnCamera;
    ImageView ivPhoto;
    TextView  tvPhotoHint;

    static final String PREF_NAME      = "student_prefs";
    static final String KEY_NAME       = "name";
    static final String KEY_GROUP      = "group";
    static final String KEY_AGE        = "age";
    static final String KEY_BIRTH_DATE = "birth_date";
    static final String KEY_PHOTO_PATH = "photo_path";

    // Путь к сохранённому фото
    String savedPhotoPath = "";

    // URI для временного фото с камеры
    Uri    photoUri;
    File   photoFile;

    // Лаунчер камеры
    ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    // Сохраняем фото в файл приложения
                    savePhotoToAppFile();
                    // Показываем фото
                    loadPhotoFromFile(savedPhotoPath);
                    Toast.makeText(this, "Фото сохранено!", Toast.LENGTH_SHORT).show();
                }
            }
    );

    // Лаунчер разрешения камеры
    ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) launchCamera();
                else Toast.makeText(this, "Нет разрешения на камеру", Toast.LENGTH_SHORT).show();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        etName       = findViewById(R.id.etName);
        spinnerGroup = findViewById(R.id.spinnerGroup);
        seekAge      = findViewById(R.id.seekAge);
        tvAgeValue   = findViewById(R.id.tvAgeValue);
        etBirthDate  = findViewById(R.id.etBirthDate);
        btnSave      = findViewById(R.id.btnSave);
        btnLoad      = findViewById(R.id.btnLoad);
        btnCamera    = findViewById(R.id.btnCamera);
        ivPhoto      = findViewById(R.id.ivPhoto);
        tvPhotoHint  = findViewById(R.id.tvPhotoHint);

        // Группы
        String[] groups = {"ИС-21", "ИС-22", "ИС-23", "ПИ-21", "ПИ-22", "КБ-21"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, groups);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGroup.setAdapter(adapter);

        // SeekBar возраст
        seekAge.setMax(23);
        seekAge.setProgress(1);
        tvAgeValue.setText("18 лет");
        seekAge.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                tvAgeValue.setText((p + 17) + " лет");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        btnSave.setOnClickListener(v -> saveData());
        btnLoad.setOnClickListener(v -> loadData());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Кнопка камеры
        btnCamera.setOnClickListener(v -> {
            if (checkSelfPermission(android.Manifest.permission.CAMERA)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                permissionLauncher.launch(android.Manifest.permission.CAMERA);
            }
        });

        // Загружаем данные при открытии
        loadData();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveData();
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadData();
    }

    private void launchCamera() {
        try {
            // Создаём временный файл для фото с камеры
            File tempFile = File.createTempFile(
                    "temp_photo", ".jpg",
                    getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            );
            photoFile = tempFile;
            photoUri  = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    tempFile
            );
            cameraLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, "Ошибка создания файла", Toast.LENGTH_SHORT).show();
        }
    }

    private void savePhotoToAppFile() {
        try {
            // Путь к постоянному файлу фото студента
            File appPhotoFile = new File(getFilesDir(), "student_photo.jpg");

            // Читаем временное фото
            Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
            if (bitmap == null) return;

            // Сжимаем и сохраняем в файл приложения
            FileOutputStream fos = new FileOutputStream(appPhotoFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();

            savedPhotoPath = appPhotoFile.getAbsolutePath();

            // Удаляем временный файл
            photoFile.delete();

        } catch (IOException e) {
            Toast.makeText(this, "Ошибка сохранения фото", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPhotoFromFile(String path) {
        if (path == null || path.isEmpty()) return;
        File file = new File(path);
        if (!file.exists()) return;

        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap != null) {
            ivPhoto.setImageBitmap(bitmap);
            ivPhoto.setVisibility(android.view.View.VISIBLE);
            tvPhotoHint.setVisibility(android.view.View.GONE);
        }
    }

    private void saveData() {
        String name      = etName.getText().toString().trim();
        int    groupPos  = spinnerGroup.getSelectedItemPosition();
        int    age       = seekAge.getProgress() + 17;
        String birthDate = etBirthDate.getText().toString().trim();

        SharedPreferences.Editor ed = getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit();
        ed.putString(KEY_NAME,       name);
        ed.putInt   (KEY_GROUP,      groupPos);
        ed.putInt   (KEY_AGE,        age);
        ed.putString(KEY_BIRTH_DATE, birthDate);
        ed.putString(KEY_PHOTO_PATH, savedPhotoPath); // сохраняем путь к фото
        ed.apply();

        Toast.makeText(this, "Данные сохранены!", Toast.LENGTH_SHORT).show();
    }

    private void loadData() {
        SharedPreferences pref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        String name      = pref.getString(KEY_NAME,       "");
        int    groupPos  = pref.getInt   (KEY_GROUP,       0);
        int    age       = pref.getInt   (KEY_AGE,        18);
        String birthDate = pref.getString(KEY_BIRTH_DATE, "");
        savedPhotoPath   = pref.getString(KEY_PHOTO_PATH, "");

        etName.setText(name);
        spinnerGroup.setSelection(groupPos);
        seekAge.setProgress(age - 17);
        tvAgeValue.setText(age + " лет");
        etBirthDate.setText(birthDate);

        // Восстанавливаем фото
        loadPhotoFromFile(savedPhotoPath);

        if (!name.isEmpty()) {
            Toast.makeText(this, "Данные восстановлены!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_exit) finishAffinity();
        return super.onOptionsItemSelected(item);
    }
}