package com.example.lab8;

public class TodoItem {
    // Делаем поля public, чтобы Adapter мог обращаться к ним напрямую (item.title)
    public int id;
    public String title;
    public String deadline;

    // Конструктор должен принимать 3 аргумента: int, String, String
    public TodoItem(int id, String title, String deadline) {
        this.id = id;
        this.title = title;
        this.deadline = deadline;
    }
}