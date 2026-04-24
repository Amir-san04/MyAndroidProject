package com.example.lab8;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "university_v2.db";
    public static final int DB_VERSION = 1;

    // Таблица задач (Todo)
    public static final String TABLE_TASKS = "tasks";
    public static final String COL_TASK_ID = "id";
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_DATE = "deadline";

    // Таблица студентов
    public static final String TABLE_STUDENTS = "students";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_GROUP = "student_group";
    public static final String COL_AGE = "age";
    public static final String COL_BIRTH_DATE = "birth_date";
    public static final String COL_PHOTO = "photo_path";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " (" +
                COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK_TITLE + " TEXT, " +
                COL_TASK_DATE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_STUDENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_GROUP + " TEXT, " +
                COL_AGE + " INTEGER, " +
                COL_BIRTH_DATE + " TEXT, " +
                COL_PHOTO + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }

    // Методы для студентов
    public void addStudent(String name, String group, int age, String birthDate, String photo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_GROUP, group);
        cv.put(COL_AGE, age);
        cv.put(COL_BIRTH_DATE, birthDate);
        cv.put(COL_PHOTO, photo);
        db.insert(TABLE_STUDENTS, null, cv);
        db.close();
    }

    public List<StudentItem> getAllStudents() {
        List<StudentItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_STUDENTS, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new StudentItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getString(4),
                        cursor.getString(5)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void updateStudent(int id, String name, String group, int age, String birthDate, String photo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_GROUP, group);
        cv.put(COL_AGE, age);
        cv.put(COL_BIRTH_DATE, birthDate);
        cv.put(COL_PHOTO, photo);
        db.update(TABLE_STUDENTS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}
