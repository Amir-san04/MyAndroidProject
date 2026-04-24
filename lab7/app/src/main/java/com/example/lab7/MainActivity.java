package com.example.lab7;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import java.util.List;

public class MainActivity extends AppCompatActivity implements StudentAdapter.OnStudentClickListener {

    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private List<Student> studentList;
    private DBHelper dbHelper;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        tabLayout = findViewById(R.id.tabLayout);
        tabLayout.getTabAt(0).select();
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 1) {
                    Intent intent = new Intent(MainActivity.this, TicTacToeActivity.class);
                    startActivity(intent);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        rvStudents = findViewById(R.id.rvStudents);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        studentList = dbHelper.getAllStudents();
        adapter = new StudentAdapter(studentList, this);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        rvStudents.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabLayout != null) {
            tabLayout.getTabAt(0).select();
        }
        studentList = dbHelper.getAllStudents();
        if (adapter != null) {
            adapter.updateData(studentList);
        }
    }

    @Override
    public void onStudentClick(int position) {
        Student student = studentList.get(position);
        Intent intent = new Intent(this, AddStudentActivity.class);
        intent.putExtra("student_id", student.getId());
        startActivity(intent);
    }
}
