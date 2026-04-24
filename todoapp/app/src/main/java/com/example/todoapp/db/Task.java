package com.example.todoapp.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String category;
    public boolean done;

    // Форматирование
    public boolean bold;
    public boolean italic;
    public boolean underline;
    public int     textColor;
    public int     fontSize;
    public int     align;

    // Дата и время
    public String date;
    public String time;
}