// Файл: app/src/main/java/com/example/intentfilter/ListItemDao.java
package com.example.intentfilter;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ListItemDao {
    @Insert
    void insert(ListItem item);

    @Query("SELECT * FROM list_items ORDER BY id DESC")
    List<ListItem> getAll();
}