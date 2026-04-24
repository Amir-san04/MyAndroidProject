package com.example.lab7;

import java.util.Calendar;

public class Student {
    private int id;
    private String name;
    private String group;
    private String birthDate;
    private String photoPath;

    public Student(int id, String name, String group, String birthDate, String photoPath) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.birthDate = birthDate;
        this.photoPath = photoPath;
    }

    public Student(String name, String group, String birthDate, String photoPath) {
        this.name = name;
        this.group = group;
        this.birthDate = birthDate;
        this.photoPath = photoPath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getGroup() { return group; }
    public String getBirthDate() { return birthDate; }
    public String getPhotoPath() { return photoPath; }

    public int getAge() {
        if (birthDate == null || birthDate.isEmpty()) return 0;
        try {
            String[] parts = birthDate.split("\\.");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);

            Calendar dob = Calendar.getInstance();
            dob.set(year, month - 1, day);

            Calendar today = Calendar.getInstance();

            int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);

            if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }
            return age;
        } catch (Exception e) {
            return 0;
        }
    }
}
