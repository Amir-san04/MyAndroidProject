package com.example.lab8;

import java.io.Serializable;

public class StudentItem implements Serializable {
    public int id;
    public String name;
    public String group;
    public int age;
    public String birthDate;
    public String photoPath;

    // Пустой конструктор нужен для Firebase
    public StudentItem() {}

    public StudentItem(int id, String name, String group, int age, String birthDate, String photoPath) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.age = age;
        this.birthDate = birthDate;
        this.photoPath = photoPath;
    }
}
