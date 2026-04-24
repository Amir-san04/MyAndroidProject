package com.example.lab7;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "students.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_GROUP = "group_name";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_BIRTH_DATE = "birth_date";
    private static final String COLUMN_PHOTO_PATH = "photo_path";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_STUDENTS_TABLE = "CREATE TABLE " + TABLE_STUDENTS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_GROUP + " TEXT,"
                + COLUMN_AGE + " INTEGER,"
                + COLUMN_BIRTH_DATE + " TEXT,"
                + COLUMN_PHOTO_PATH + " TEXT" + ")";
        db.execSQL(CREATE_STUDENTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }

    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_GROUP, student.getGroup());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_BIRTH_DATE, student.getBirthDate());
        values.put(COLUMN_PHOTO_PATH, student.getPhotoPath());

        long id = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        return id;
    }

    public Student getStudent(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Student student = cursorToStudent(cursor);
            cursor.close();
            return student;
        }
        return null;
    }

    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_STUDENTS;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                studentList.add(cursorToStudent(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return studentList;
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_GROUP, student.getGroup());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_BIRTH_DATE, student.getBirthDate());
        values.put(COLUMN_PHOTO_PATH, student.getPhotoPath());

        return db.update(TABLE_STUDENTS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())});
    }

    public void deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    public Student getLastStudent() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, null, null, null, null, COLUMN_ID + " DESC", "1");
        if (cursor != null && cursor.moveToFirst()) {
            Student student = cursorToStudent(cursor);
            cursor.close();
            return student;
        }
        return null;
    }

    private Student cursorToStudent(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String group = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GROUP));
        String birthDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BIRTH_DATE));
        String photoPath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_PATH));
        return new Student(id, name, group, birthDate, photoPath);
    }
}
