package com.example.lab8;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import java.io.File;
import java.util.Calendar;
import java.util.UUID;

public class AddStudentActivity extends AppCompatActivity {
    private EditText etName, etBirthDate;
    private Spinner spGroup;
    private SeekBar sbAge;
    private TextView tvAgeLabel;
    private ImageView ivPhoto;
    private Button btnSave;
    private String currentPhotoPath = "";
    private DBHelper dbHelper;
    private StudentItem editingStudent = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        dbHelper = new DBHelper(this);
        initViews();

        editingStudent = (StudentItem) getIntent().getSerializableExtra("student");
        if (editingStudent != null) {
            fillData(editingStudent);
            btnSave.setText("Обновить");
        }

        findViewById(R.id.btnCapturePhoto).setOnClickListener(v -> takePhoto());
        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void initViews() {
        etName = findViewById(R.id.etAddName);
        etBirthDate = findViewById(R.id.etBirthDate);
        if (etBirthDate == null) {
            // Если в layout нет etBirthDate, создадим его программно или сообщим об ошибке
            // Но лучше обновим layout
        }
        spGroup = findViewById(R.id.spAddGroup);
        sbAge = findViewById(R.id.sbAddAge);
        tvAgeLabel = findViewById(R.id.tvAddAgeLabel);
        ivPhoto = findViewById(R.id.ivAddPhoto);
        btnSave = findViewById(R.id.btnSaveStudent);

        String[] groups = {"ИС-21", "ИС-22", "ИС-23", "ИС-24"};
        spGroup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groups));

        sbAge.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvAgeLabel.setText("Возраст: " + progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        if (etBirthDate != null) {
            etBirthDate.setOnClickListener(v -> showDatePicker());
        }
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            String dateStr = String.format("%02d.%02d.%d", d, m + 1, y);
            etBirthDate.setText(dateStr);
            calculateAndSetAge(y, m, d);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void calculateAndSetAge(int year, int month, int day) {
        Calendar dob = Calendar.getInstance();
        dob.set(year, month, day);
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) age--;
        int finalAge = Math.max(16, Math.min(60, age));
        sbAge.setProgress(finalAge);
        tvAgeLabel.setText("Возраст: " + finalAge);
    }

    private void fillData(StudentItem student) {
        etName.setText(student.name);
        if (etBirthDate != null) etBirthDate.setText(student.birthDate);
        sbAge.setProgress(student.age);
        tvAgeLabel.setText("Возраст: " + student.age);
        currentPhotoPath = student.photoPath;
        if (currentPhotoPath != null && new File(currentPhotoPath).exists()) {
            ivPhoto.setImageBitmap(BitmapFactory.decodeFile(currentPhotoPath));
        }
        
        ArrayAdapter adapter = (ArrayAdapter) spGroup.getAdapter();
        int pos = adapter.getPosition(student.group);
        spGroup.setSelection(pos);
    }

    private void takePhoto() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File storageDir = getExternalFilesDir("Images");
        if (!storageDir.exists()) storageDir.mkdirs();
        
        File photoFile = new File(storageDir, "student_" + UUID.randomUUID().toString() + ".jpg");
        currentPhotoPath = photoFile.getAbsolutePath();
        
        Uri photoURI = FileProvider.getUriForFile(this, "com.example.lab8.fileprovider", photoFile);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
        startActivityForResult(intent, 101);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK) {
            ivPhoto.setImageBitmap(BitmapFactory.decodeFile(currentPhotoPath));
        }
    }

    private void saveStudent() {
        String name = etName.getText().toString().trim();
        String group = spGroup.getSelectedItem().toString();
        String birth = etBirthDate != null ? etBirthDate.getText().toString() : "";
        int age = sbAge.getProgress();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
            return;
        }

        if (editingStudent == null) {
            dbHelper.addStudent(name, group, age, birth, currentPhotoPath);
        } else {
            dbHelper.updateStudent(editingStudent.id, name, group, age, birth, currentPhotoPath);
        }
        finish();
    }
}
