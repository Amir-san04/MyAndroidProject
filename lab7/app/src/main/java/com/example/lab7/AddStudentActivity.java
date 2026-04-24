package com.example.lab7;

import android.app.DatePickerDialog;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.*;
import java.util.Calendar;
import java.util.Locale;

public class AddStudentActivity extends AppCompatActivity {

    EditText etName, etBirthDate;
    Spinner spinnerGroup;
    TextView tvAge, tvTitle;
    ImageView ivPhoto;
    TextView tvPhotoHint;
    Button btnSave, btnCamera, btnLoad, btnDelete;

    String savedPhotoPath = "";
    Uri photoUri;
    File tempPhotoFile;
    int studentId = -1;
    DBHelper dbHelper;

    ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    copyTempPhotoToAppStorage();
                    showPhoto(savedPhotoPath);
                }
            }
    );

    ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) openCamera();
                else Toast.makeText(this, "Нет доступа к камере", Toast.LENGTH_SHORT).show();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        dbHelper = new DBHelper(this);

        etName = findViewById(R.id.etName);
        etBirthDate = findViewById(R.id.etBirthDate);
        spinnerGroup = findViewById(R.id.spinnerGroup);
        tvAge = findViewById(R.id.tvAge);
        tvTitle = findViewById(R.id.tvTitle);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvPhotoHint = findViewById(R.id.tvPhotoHint);
        btnSave = findViewById(R.id.btnSave);
        btnCamera = findViewById(R.id.btnCamera);
        btnLoad = findViewById(R.id.btnLoad);
        btnDelete = findViewById(R.id.btnDelete);

        String[] groups = {"ИС-21", "ИС-22", "ИС-23", "ПИ-21", "ПИ-22", "КБ-21"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, groups);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGroup.setAdapter(adapter);

        studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId != -1) {
            loadStudentData(studentId);
            tvTitle.setText("Редактировать студента");
            btnDelete.setVisibility(View.VISIBLE);
        }

        etBirthDate.setOnClickListener(v -> showDatePicker());
        btnCamera.setOnClickListener(v -> {
            if (checkSelfPermission(android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                permissionLauncher.launch(android.Manifest.permission.CAMERA);
            }
        });

        btnSave.setOnClickListener(v -> saveStudent());
        btnLoad.setOnClickListener(v -> restoreLastStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());
    }

    private void loadStudentData(int id) {
        Student s = dbHelper.getStudent(id);
        if (s != null) {
            displayStudent(s);
        }
    }

    private void displayStudent(Student s) {
        etName.setText(s.getName());
        etBirthDate.setText(s.getBirthDate());
        savedPhotoPath = s.getPhotoPath();
        showPhoto(savedPhotoPath);

        ArrayAdapter adapter = (ArrayAdapter) spinnerGroup.getAdapter();
        int pos = adapter.getPosition(s.getGroup());
        spinnerGroup.setSelection(pos);

        if (s.getBirthDate() != null && !s.getBirthDate().isEmpty()) {
            String[] parts = s.getBirthDate().split("\\.");
            updateAge(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[0]));
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR) - 18;
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%02d.%02d.%04d", dayOfMonth, monthOfYear + 1, year1);
                    etBirthDate.setText(selectedDate);
                    updateAge(year1, monthOfYear, dayOfMonth);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void updateAge(int year, int month, int day) {
        Calendar dob = Calendar.getInstance();
        dob.set(year, month, day);
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) age--;
        tvAge.setText(String.valueOf(age));
    }

    private void saveStudent() {
        String name = etName.getText().toString().trim();
        String group = spinnerGroup.getSelectedItem().toString();
        String birthDate = etBirthDate.getText().toString().trim();

        if (name.isEmpty() || birthDate.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (studentId == -1) {
            Student student = new Student(name, group, birthDate, savedPhotoPath);
            dbHelper.addStudent(student);
        } else {
            Student student = new Student(studentId, name, group, birthDate, savedPhotoPath);
            dbHelper.updateStudent(student);
        }
        
        Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void restoreLastStudent() {
        Student lastStudent = dbHelper.getLastStudent();
        if (lastStudent != null) {
            displayStudent(lastStudent);
            Toast.makeText(this, "Последние данные загружены", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "База данных пуста", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteStudent() {
        if (studentId != -1) {
            dbHelper.deleteStudent(studentId);
            Toast.makeText(this, "Студент удален", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void openCamera() {
        try {
            tempPhotoFile = File.createTempFile("temp_" + System.currentTimeMillis(), ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
            photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", tempPhotoFile);
            cameraLauncher.launch(photoUri);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void copyTempPhotoToAppStorage() {
        try {
            // Используем getExternalFilesDir вместо getFilesDir для возможности синхронизации через ADB
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File dest = new File(storageDir, "photo_" + System.currentTimeMillis() + ".jpg");

            InputStream in = new FileInputStream(tempPhotoFile);
            OutputStream out = new FileOutputStream(dest);
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            in.close();
            out.close();
            savedPhotoPath = dest.getAbsolutePath();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void showPhoto(String path) {
        if (path == null || path.isEmpty()) return;
        File file = new File(path);
        if (file.exists()) {
            ivPhoto.setImageBitmap(BitmapFactory.decodeFile(path));
            ivPhoto.setVisibility(View.VISIBLE);
            tvPhotoHint.setVisibility(View.GONE);
        }
    }
}
