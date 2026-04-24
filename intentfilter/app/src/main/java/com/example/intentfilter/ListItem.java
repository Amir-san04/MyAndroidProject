// Файл: app/src/main/java/com/example/intentfilter/ListItem.java
package com.example.intentfilter;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "list_items")
public class ListItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String text;
    public int color;     // ARGB цвет (например 0xFFE53935)
    public float fontSize; // размер шрифта в sp
}