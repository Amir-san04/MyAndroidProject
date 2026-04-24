// app/src/main/java/com/example/todoapp/db/TaskDao.java
package com.example.todoapp.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Query("SELECT * FROM tasks WHERE category = :category ORDER BY id DESC")
    List<Task> getByCategory(String category);

    @Query("SELECT * FROM tasks WHERE id = :id")
    Task getById(int id);

    @Query("DELETE FROM tasks WHERE id = :id")
    void deleteById(int id);
}