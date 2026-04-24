// Файл: app/src/main/java/com/example/intentfilter/Note.java
package com.example.intentfilter;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String text;
    public String date;   // "дд.мм.гггг"
    public String time;   // "чч:мм"
}