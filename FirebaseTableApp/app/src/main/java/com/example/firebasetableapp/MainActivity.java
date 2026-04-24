package com.example.firebasetableapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    RecyclerView recyclerView;
    FileAdapter adapter;
    List<TableFile> fileList = new ArrayList<>();
    TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new FileAdapter(fileList, file -> openTable(file));
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> showCreateTableDialog());

        loadFiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }

    private void loadFiles() {
        db.collection("tables")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    fileList.clear();
                    for (DocumentSnapshot doc : snapshot) {
                        TableFile file = new TableFile();
                        file.id = doc.getId();
                        file.name = doc.getString("name");
                        file.rows = doc.getLong("rows") != null ? doc.getLong("rows").intValue() : 0;
                        file.cols = doc.getLong("cols") != null ? doc.getLong("cols").intValue() : 0;
                        com.google.firebase.Timestamp ts = doc.getTimestamp("createdAt");
                        file.createdAt = ts != null ? ts.toDate().getTime() : 0;
                        fileList.add(file);
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void showCreateTableDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Новая таблица");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_table, null);
        builder.setView(dialogView);

        EditText etTableName = dialogView.findViewById(R.id.etTableName);
        EditText etRows = dialogView.findViewById(R.id.etRows);
        EditText etCols = dialogView.findViewById(R.id.etCols);

        builder.setPositiveButton("Создать", (dialog, which) -> {
            String name = etTableName.getText().toString().trim();
            String rowsStr = etRows.getText().toString().trim();
            String colsStr = etCols.getText().toString().trim();

            if (name.isEmpty()) name = "Таблица";
            int rows = rowsStr.isEmpty() ? 10 : Integer.parseInt(rowsStr);
            int cols = colsStr.isEmpty() ? 5 : Integer.parseInt(colsStr);

            createTable(name, rows, cols);
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void createTable(String name, int rows, int cols) {
        Map<String, Object> tableData = new HashMap<>();
        tableData.put("name", name);
        tableData.put("rows", rows);
        tableData.put("cols", cols);
        tableData.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        // Create empty cell data
        Map<String, Object> cells = new HashMap<>();
        // Initialize column headers A, B, C, ...
        List<String> headers = new ArrayList<>();
        for (int c = 0; c < cols; c++) {
            headers.add(getColName(c));
        }
        tableData.put("headers", headers);
        tableData.put("cells", cells);

        db.collection("tables")
                .add(tableData)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Таблица создана!", Toast.LENGTH_SHORT).show();
                    TableFile file = new TableFile();
                    file.id = docRef.getId();
                    file.name = name;
                    file.rows = rows;
                    file.cols = cols;
                    file.createdAt = System.currentTimeMillis();
                    openTable(file);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void openTable(TableFile file) {
        Intent intent = new Intent(this, TableActivity.class);
        intent.putExtra("tableId", file.id);
        intent.putExtra("tableName", file.name);
        intent.putExtra("tableRows", file.rows);
        intent.putExtra("tableCols", file.cols);
        startActivity(intent);
    }

    private String getColName(int index) {
        StringBuilder sb = new StringBuilder();
        index++;
        while (index > 0) {
            index--;
            sb.insert(0, (char) ('A' + index % 26));
            index /= 26;
        }
        return sb.toString();
    }

    // ---- Adapter ----
    static class FileAdapter extends RecyclerView.Adapter<FileAdapter.VH> {
        List<TableFile> data;
        interface OnClick { void onClick(TableFile f); }
        OnClick listener;

        FileAdapter(List<TableFile> data, OnClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @Override public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file, parent, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(VH h, int pos) {
            TableFile f = data.get(pos);
            h.tvName.setText(f.name);
            h.tvInfo.setText(f.rows + " стр × " + f.cols + " ст");
            String date = f.createdAt > 0
                    ? DateFormat.format("dd.MM.yyyy", new Date(f.createdAt)).toString()
                    : "";
            h.tvDate.setText(date);
            h.itemView.setOnClickListener(v -> listener.onClick(f));
        }

        @Override public int getItemCount() { return data.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvInfo, tvDate;
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvFileName);
                tvInfo = v.findViewById(R.id.tvFileInfo);
                tvDate = v.findViewById(R.id.tvFileDate);
            }
        }
    }
}