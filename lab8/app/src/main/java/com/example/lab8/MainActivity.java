package com.example.lab8;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.File;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int CAMERA_REQUEST_CODE = 101;

    private EditText etName, etBirthDate;
    private Spinner spGroup;
    private SeekBar sbAge;
    private TextView tvAgeLabel;
    private ImageView imgStudent;
    private RecyclerView rvStudents;
    private ScrollView formContainer;
    
    private DBHelper dbHelper;
    private String currentPhotoPath = "";
    private int selectedStudentId = -1;

    // Firebase
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        mDatabase = FirebaseDatabase.getInstance().getReference("students");
        
        initViews();
        loadStudents();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etBirthDate = findViewById(R.id.etBirthDate);
        spGroup = findViewById(R.id.spGroup);
        sbAge = findViewById(R.id.sbAge);
        tvAgeLabel = findViewById(R.id.tvAgeLabel);
        imgStudent = findViewById(R.id.imgStudent);
        rvStudents = findViewById(R.id.rvStudents);
        formContainer = findViewById(R.id.formContainer);
        
        rvStudents.setLayoutManager(new LinearLayoutManager(this));

        String[] groups = {"ИС-21", "ИС-22", "ИС-23", "ИС-24"};
        spGroup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groups));

        sbAge.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean f) { tvAgeLabel.setText("Возраст: " + p); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        etBirthDate.setOnClickListener(v -> showDatePicker());

        findViewById(R.id.btnPhoto).setOnClickListener(v -> checkPermissionAndTakePhoto());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveOrUpdate());
        findViewById(R.id.btnGoToTodo).setOnClickListener(v -> 
                startActivity(new Intent(this, TodoActivity.class)));
        
        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            selectedStudentId = -1;
            clearForm();
            formContainer.setVisibility(View.VISIBLE);
        });
    }

    private void checkPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            takePhoto();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                takePhoto();
            } else {
                Toast.makeText(this, "Разрешение на камеру отклонено", Toast.LENGTH_SHORT).show();
            }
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

    private void takePhoto() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File photoFile = new File(getExternalFilesDir("Images"), "student_" + UUID.randomUUID().toString() + ".jpg");
        currentPhotoPath = photoFile.getAbsolutePath();
        Uri uri = FileProvider.getUriForFile(this, "com.example.lab8.fileprovider", photoFile);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
        startActivityForResult(intent, CAMERA_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent d) {
        super.onActivityResult(req, res, d);
        if (req == CAMERA_REQUEST_CODE && res == RESULT_OK) {
            imgStudent.setImageBitmap(BitmapFactory.decodeFile(currentPhotoPath));
        }
    }

    private void saveOrUpdate() {
        String name = etName.getText().toString().trim();
        String group = spGroup.getSelectedItem().toString();
        String birth = etBirthDate.getText().toString();
        int age = sbAge.getProgress();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedStudentId == -1) {
            // SQLite
            dbHelper.addStudent(name, group, age, birth, currentPhotoPath);
            // Firebase (используем имя или UUID как ключ)
            String firebaseId = UUID.randomUUID().toString();
            StudentItem firebaseStudent = new StudentItem(0, name, group, age, birth, currentPhotoPath);
            mDatabase.child(firebaseId).setValue(firebaseStudent);
        } else {
            // SQLite
            dbHelper.updateStudent(selectedStudentId, name, group, age, birth, currentPhotoPath);
            // Firebase (упрощенно по имени, так как в SQLite ID инкрементный и может не совпадать)
            mDatabase.child(String.valueOf(selectedStudentId)).setValue(new StudentItem(selectedStudentId, name, group, age, birth, currentPhotoPath));
        }
        clearForm();
        loadStudents();
    }

    private void loadStudents() {
        List<StudentItem> list = dbHelper.getAllStudents();
        StudentAdapter adapter = new StudentAdapter(list, new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onDeleteClick(int id) {
                // SQLite
                dbHelper.deleteStudent(id);
                // Firebase
                mDatabase.child(String.valueOf(id)).removeValue();
                loadStudents();
            }

            @Override
            public void onItemClick(StudentItem s) {
                selectedStudentId = s.id;
                etName.setText(s.name);
                etBirthDate.setText(s.birthDate);
                sbAge.setProgress(s.age);
                currentPhotoPath = s.photoPath;
                if (currentPhotoPath != null && new File(currentPhotoPath).exists()) {
                    imgStudent.setImageBitmap(BitmapFactory.decodeFile(currentPhotoPath));
                } else {
                    imgStudent.setImageResource(R.mipmap.ic_launcher);
                }
                ArrayAdapter adapter = (ArrayAdapter) spGroup.getAdapter();
                spGroup.setSelection(adapter.getPosition(s.group));
                ((Button)findViewById(R.id.btnSave)).setText("Обновить");
                formContainer.setVisibility(View.VISIBLE);
            }
        });
        rvStudents.setAdapter(adapter);
    }

    private void clearForm() {
        etName.setText("");
        etBirthDate.setText("");
        sbAge.setProgress(18);
        imgStudent.setImageResource(R.mipmap.ic_launcher);
        currentPhotoPath = "";
        selectedStudentId = -1;
        ((Button)findViewById(R.id.btnSave)).setText("Сохранить");
    }
}
