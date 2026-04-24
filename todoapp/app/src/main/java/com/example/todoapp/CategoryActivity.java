package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.db.AppDatabase;
import com.example.todoapp.db.Task;

import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    AppDatabase  db;
    TaskAdapter  adapter;
    List<Task>   taskList;
    String       category;
    RecyclerView rv;

    // ID для контекстного меню
    final int CTX_EDIT   = 1;
    final int CTX_DELETE = 2;
    final int CTX_DONE   = 3;

    // Текущая задача для контекстного меню
    Task contextTask = null;

    // Показывать ли расширенное меню
    boolean showExtended = false;

    // Лаунчер для DeleteConfirmActivity
    ActivityResultLauncher<Intent> deleteLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int taskId = result.getData().getIntExtra("task_id", -1);
                    if (taskId != -1) {
                        db.taskDao().deleteById(taskId);
                        refreshList();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        category = getIntent().getStringExtra("category");
        db       = AppDatabase.getInstance(this);

        TextView tvTitle = findViewById(R.id.tvCategoryTitle);
        tvTitle.setText(category);

        rv = findViewById(R.id.rvTasks);
        rv.setLayoutManager(new LinearLayoutManager(this));

        loadTasks();

        // Кнопка добавить
        findViewById(R.id.btnAddTask).setOnClickListener(v -> openEditor(null));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void loadTasks() {
        taskList = db.taskDao().getByCategory(category);
        adapter  = new TaskAdapter(
                taskList,
                (task, checked) -> {
                    task.done = checked;
                    db.taskDao().update(task);
                    adapter.notifyDataSetChanged();
                },
                task -> openEditor(task),
                task -> {
                    // Долгое нажатие — сохраняем задачу и открываем контекстное меню
                    contextTask = task;
                }
        );
        rv.setAdapter(adapter);

        // Регистрируем RecyclerView для контекстного меню
        registerForContextMenu(rv);
    }

    // ===== CONTEXT MENU =====

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        if (contextTask != null) {
            menu.setHeaderTitle(contextTask.title);
            menu.add(0, CTX_EDIT,   0, "✏️ Редактировать");
            menu.add(0, CTX_DELETE, 1, "🗑️ Удалить");
            menu.add(0, CTX_DONE,   2, contextTask.done
                    ? "↩️ Отметить невыполненным"
                    : "✅ Отметить выполненным");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (contextTask == null) return super.onContextItemSelected(item);

        int id = item.getItemId();

        if (id == CTX_EDIT) {
            openEditor(contextTask);

        } else if (id == CTX_DELETE) {
            Intent intent = new Intent(this, DeleteConfirmActivity.class);
            intent.putExtra("task_title", contextTask.title);
            intent.putExtra("task_id",    contextTask.id);
            deleteLauncher.launch(intent);

        } else if (id == CTX_DONE) {
            contextTask.done = !contextTask.done;
            db.taskDao().update(contextTask);
            refreshList();
            Toast.makeText(this,
                    contextTask.done ? "Отмечено выполненным" : "Отмечено невыполненным",
                    Toast.LENGTH_SHORT).show();
        }

        return super.onContextItemSelected(item);
    }

    // ===== OPTIONS MENU =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_category, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        // Показываем расширенную группу только если включено
        menu.setGroupVisible(R.id.group_extended, showExtended);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_add_task) {
            openEditor(null);

        } else if (id == R.id.menu_show_extended) {
            // Переключаем расширенное меню
            showExtended = !showExtended;
            item.setChecked(showExtended);
            Toast.makeText(this,
                    showExtended ? "Расширенное меню включено" : "Расширенное меню выключено",
                    Toast.LENGTH_SHORT).show();
            invalidateOptionsMenu(); // перерисовать меню

        } else if (id == R.id.menu_save) {
            Toast.makeText(this, "Сохранить", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_copy) {
            Toast.makeText(this, "Копировать", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_paste) {
            Toast.makeText(this, "Вставить", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_cut) {
            Toast.makeText(this, "Вырезать", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_save_as) {
            Toast.makeText(this, "Сохранить как", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_exit) {
            finishAffinity();
        }

        return super.onOptionsItemSelected(item);
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ =====

    private void openEditor(Task task) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra("category", category);
        if (task != null) intent.putExtra("task_id", task.id);
        startActivity(intent);
    }

    private void refreshList() {
        taskList.clear();
        taskList.addAll(db.taskDao().getByCategory(category));
        adapter.notifyDataSetChanged();
    }
}