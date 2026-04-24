package com.example.lab8;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TodoActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private EditText etTitle, etDeadline;
    private RecyclerView rv;
    private List<TodoItem> taskList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) { getSupportActionBar().hide(); }

        setContentView(R.layout.activity_todo);

        dbHelper = new DBHelper(this);
        etTitle = findViewById(R.id.etTodoTitle);
        etDeadline = findViewById(R.id.etTodoDeadline);
        rv = findViewById(R.id.rvTodo);
        rv.setLayoutManager(new LinearLayoutManager(this));

        etDeadline.setOnClickListener(v -> showDateTimeDialog());
        findViewById(R.id.btnAddTodo).setOnClickListener(v -> addTask());
        findViewById(R.id.btnShowTodo).setOnClickListener(v -> loadTasks());

        loadTasks();
    }

    private void showDateTimeDialog() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            new TimePickerDialog(this, (view2, h, min) -> {
                etDeadline.setText(String.format("%02d.%02d.%d %02d:%02d", d, m + 1, y, h, min));
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void addTask() {
        String title = etTitle.getText().toString().trim();
        String date = etDeadline.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBHelper.COL_TASK_TITLE, title);
        cv.put(DBHelper.COL_TASK_DATE, date);

        db.insert(DBHelper.TABLE_TASKS, null, cv);
        db.close();

        etTitle.setText("");
        etDeadline.setText("");
        loadTasks();
    }

    private void loadTasks() {
        taskList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DBHelper.TABLE_TASKS, null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                taskList.add(new TodoItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TASK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TASK_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TASK_DATE))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();

        TodoAdapter adapter = new TodoAdapter(taskList, id -> {
            SQLiteDatabase d = dbHelper.getWritableDatabase();
            d.delete(DBHelper.TABLE_TASKS, DBHelper.COL_TASK_ID + "=?", new String[]{String.valueOf(id)});
            d.close();
            loadTasks();
        });
        rv.setAdapter(adapter);
    }
}
