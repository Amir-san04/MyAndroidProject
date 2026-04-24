package com.example.firebasetableapp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.firestore.*;
import java.util.*;

public class TableActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String tableId, tableName;
    int tableRows, tableCols;

    // Data: cells[row][col] = value string
    String[][] cells;
    List<String> headers;

    // UI
    LinearLayout tableContainer;
    EditText etFormulaBar;
    TextView tvCellAddress;

    // Toolbar buttons
    ImageButton btnBold, btnItalic, btnAlignLeft, btnAlignCenter, btnAlignRight;
    boolean isBold = false, isItalic = false;

    // Selected cell
    int selectedRow = -1, selectedCol = -1;
    EditText[][] cellViews;

    // Styling per cell: [row][col] -> style flags
    boolean[][] boldMap;
    boolean[][] italicMap;
    int[][] alignMap; // 0=left,1=center,2=right

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_table);

        tableId = getIntent().getStringExtra("tableId");
        tableName = getIntent().getStringExtra("tableName");
        tableRows = getIntent().getIntExtra("tableRows", 10);
        tableCols = getIntent().getIntExtra("tableCols", 5);

        cells = new String[tableRows][tableCols];
        boldMap = new boolean[tableRows][tableCols];
        italicMap = new boolean[tableRows][tableCols];
        alignMap = new int[tableRows][tableCols];
        headers = new ArrayList<>();
        for (int c = 0; c < tableCols; c++) headers.add(getColName(c));

        // Init empty
        for (String[] row : cells) Arrays.fill(row, "");

        // Setup toolbar
        getSupportActionBar();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(tableName);
        }

        tableContainer = findViewById(R.id.tableContainer);
        etFormulaBar = findViewById(R.id.etFormulaBar);
        etFormulaBar.setHintTextColor(Color.parseColor("#9AA0A6"));
        tvCellAddress = findViewById(R.id.tvCellAddress);
        btnBold = findViewById(R.id.btnBold);
        btnItalic = findViewById(R.id.btnItalic);
        btnAlignLeft = findViewById(R.id.btnAlignLeft);
        btnAlignCenter = findViewById(R.id.btnAlignCenter);
        btnAlignRight = findViewById(R.id.btnAlignRight);

        setupToolbarButtons();
        loadTableData();
    }

    private void setupToolbarButtons() {
        btnBold.setOnClickListener(v -> {
            if (selectedRow >= 0 && selectedCol >= 0) {
                boldMap[selectedRow][selectedCol] = !boldMap[selectedRow][selectedCol];
                applyStyleToCell(selectedRow, selectedCol);
                saveCell(selectedRow, selectedCol);
            }
        });
        btnItalic.setOnClickListener(v -> {
            if (selectedRow >= 0 && selectedCol >= 0) {
                italicMap[selectedRow][selectedCol] = !italicMap[selectedRow][selectedCol];
                applyStyleToCell(selectedRow, selectedCol);
                saveCell(selectedRow, selectedCol);
            }
        });
        btnAlignLeft.setOnClickListener(v -> setAlign(0));
        btnAlignCenter.setOnClickListener(v -> setAlign(1));
        btnAlignRight.setOnClickListener(v -> setAlign(2));
    }

    private void setAlign(int align) {
        if (selectedRow < 0 || selectedCol < 0) return;
        alignMap[selectedRow][selectedCol] = align;
        applyStyleToCell(selectedRow, selectedCol);
        saveCell(selectedRow, selectedCol);
    }

    private void loadTableData() {
        db = FirebaseFirestore.getInstance();
        db.collection("tables").document(tableId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        List<String> hdrs = (List<String>) doc.get("headers");
                        if (hdrs != null) headers = hdrs;

                        Map<String, Object> cellData = (Map<String, Object>) doc.get("cells");
                        if (cellData != null) {
                            for (Map.Entry<String, Object> entry : cellData.entrySet()) {
                                // key format: "r_c"
                                String[] parts = entry.getKey().split("_");
                                if (parts.length == 2) {
                                    try {
                                        int r = Integer.parseInt(parts[0]);
                                        int c = Integer.parseInt(parts[1]);
                                        if (r < tableRows && c < tableCols && entry.getValue() != null) {
                                            if (entry.getValue() instanceof Map) {
                                                Map<String, Object> cellObj = (Map<String, Object>) entry.getValue();
                                                cells[r][c] = cellObj.get("v") != null ? cellObj.get("v").toString() : "";
                                                boldMap[r][c] = Boolean.TRUE.equals(cellObj.get("b"));
                                                italicMap[r][c] = Boolean.TRUE.equals(cellObj.get("i"));
                                                Long al = cellObj.get("a") instanceof Long ? (Long) cellObj.get("a") : 0L;
                                                alignMap[r][c] = al.intValue();
                                            } else {
                                                cells[r][c] = entry.getValue().toString();
                                            }
                                        }
                                    } catch (NumberFormatException ignored) {}
                                }
                            }
                        }
                    }
                    buildTable();
                })
                .addOnFailureListener(e -> buildTable());
    }

    private void buildTable() {
        tableContainer.removeAllViews();
        cellViews = new EditText[tableRows][tableCols];

        // ── Adaptive sizing ──────────────────────────────────────────────
        // Get usable screen dimensions (after status bar, action bar, etc.)
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int screenW = dm.widthPixels;
        int screenH = dm.heightPixels;

        // Reserve space for: ActionBar (~56dp), formatting toolbar (44dp),
        // formula bar (40dp), separator (1dp), bottom nav/gesture (~48dp)
        int reservedVerticalPx = dpToPx(56 + 44 + 40 + 1 + 48);
        int usableH = screenH - reservedVerticalPx;

        // Row-number column width: shrinks when many rows need 3+ digits
        int rowNumWidth;
        if (tableRows > 99) rowNumWidth = dpToPx(38);
        else if (tableRows > 9) rowNumWidth = dpToPx(32);
        else rowNumWidth = dpToPx(28);

        // Available width for data columns
        int usableW = screenW - rowNumWidth;

        // Minimum readable sizes
        final int MIN_CELL_W = dpToPx(36);
        final int MIN_CELL_H = dpToPx(22);
        final int MAX_CELL_W = dpToPx(120);
        final int MAX_CELL_H = dpToPx(48);

        // Calculate ideal sizes that make everything fit without scrolling
        int cellWidth  = Math.max(MIN_CELL_W, Math.min(MAX_CELL_W, usableW / tableCols));
        int cellHeight = Math.max(MIN_CELL_H, Math.min(MAX_CELL_H, usableH / (tableRows + 1))); // +1 for header

        // Scale font size proportionally to cell height
        float textSizeSp = Math.max(8f, Math.min(13f, cellHeight / dm.scaledDensity * 0.55f));
        // ─────────────────────────────────────────────────────────────────

        // Header row (A, B, C...)
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setBackgroundColor(Color.parseColor("#E8EAED"));

        // Corner cell
        TextView corner = makeHeaderCell("", rowNumWidth, cellHeight, textSizeSp);
        corner.setBackgroundColor(Color.parseColor("#D0D3D9"));
        headerRow.addView(corner);

        for (int c = 0; c < tableCols; c++) {
            String label = c < headers.size() ? headers.get(c) : getColName(c);
            TextView hCell = makeHeaderCell(label, cellWidth, cellHeight, textSizeSp);
            final int col = c;
            hCell.setOnClickListener(v -> selectColumn(col));
            headerRow.addView(hCell);
        }
        tableContainer.addView(headerRow);

        // Data rows
        for (int r = 0; r < tableRows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            // Row number
            TextView rowNum = makeHeaderCell(String.valueOf(r + 1), rowNumWidth, cellHeight, textSizeSp);
            rowNum.setBackgroundColor(Color.parseColor("#E8EAED"));
            final int rowIdx = r;
            rowNum.setOnClickListener(v -> selectRow(rowIdx));
            row.addView(rowNum);

            for (int c = 0; c < tableCols; c++) {
                EditText cell = makeCellView(r, c, cellWidth, cellHeight, textSizeSp);
                cellViews[r][c] = cell;
                row.addView(cell);
            }

            if (r % 2 == 0) row.setBackgroundColor(Color.WHITE);
            else row.setBackgroundColor(Color.parseColor("#F8F9FA"));

            tableContainer.addView(row);
        }
    }

    private EditText makeCellView(int r, int c, int width, int height, float textSizeSp) {
        EditText et = new EditText(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        et.setLayoutParams(lp);
        int pad = Math.max(dpToPx(2), Math.min(dpToPx(4), width / 10));
        et.setPadding(pad, 0, pad, 0);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setBackgroundResource(R.drawable.cell_border);
        et.setTextSize(textSizeSp);
        et.setText(cells[r][c]);
        et.setTextColor(Color.parseColor("#202124"));

        applyStyleToCell(r, c, et);

        et.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                selectCell(r, c);
            }
        });

        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int cnt, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int cnt) {}
            @Override public void afterTextChanged(Editable s) {
                if (selectedRow == r && selectedCol == c) {
                    cells[r][c] = s.toString();
                    etFormulaBar.removeTextChangedListener(formulaWatcher);
                    etFormulaBar.setText(s.toString());
                    etFormulaBar.addTextChangedListener(formulaWatcher);
                }
                // Auto-save after typing (debounce handled by Firebase)
                saveCell(r, c);
            }
        });

        return et;
    }

    private final TextWatcher formulaWatcher = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int st, int cnt, int a) {}
        @Override public void onTextChanged(CharSequence s, int st, int b, int cnt) {}
        @Override public void afterTextChanged(Editable s) {
            if (selectedRow >= 0 && selectedCol >= 0 && cellViews != null) {
                cells[selectedRow][selectedCol] = s.toString();
                EditText cv = cellViews[selectedRow][selectedCol];
                cv.removeTextChangedListener(null);
                cv.setText(s.toString());
                cv.setSelection(cv.getText().length());
            }
        }
    };

    private void selectCell(int r, int c) {
        // Deselect previous
        if (selectedRow >= 0 && selectedCol >= 0 && cellViews != null) {
            cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_border);
        }
        selectedRow = r;
        selectedCol = c;
        cellViews[r][c].setBackgroundResource(R.drawable.cell_selected);

        // Update address bar
        tvCellAddress.setText(getColName(c) + (r + 1));

        // Update formula bar
        etFormulaBar.removeTextChangedListener(formulaWatcher);
        etFormulaBar.setText(cells[r][c]);
        etFormulaBar.addTextChangedListener(formulaWatcher);

        // Update toolbar button states
        btnBold.setAlpha(boldMap[r][c] ? 1.0f : 0.5f);
        btnItalic.setAlpha(italicMap[r][c] ? 1.0f : 0.5f);
    }

    private void selectRow(int row) {
        for (int c = 0; c < tableCols; c++) {
            cellViews[row][c].setBackgroundResource(R.drawable.cell_selected);
        }
    }

    private void selectColumn(int col) {
        for (int r = 0; r < tableRows; r++) {
            cellViews[r][col].setBackgroundResource(R.drawable.cell_selected);
        }
    }

    private void applyStyleToCell(int r, int c) {
        if (cellViews != null && cellViews[r][c] != null) {
            applyStyleToCell(r, c, cellViews[r][c]);
        }
    }

    private void applyStyleToCell(int r, int c, EditText et) {
        int style = Typeface.NORMAL;
        if (boldMap[r][c] && italicMap[r][c]) style = Typeface.BOLD_ITALIC;
        else if (boldMap[r][c]) style = Typeface.BOLD;
        else if (italicMap[r][c]) style = Typeface.ITALIC;
        et.setTypeface(null, style);

        switch (alignMap[r][c]) {
            case 1: et.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL); break;
            case 2: et.setGravity(Gravity.END | Gravity.CENTER_VERTICAL); break;
            default: et.setGravity(Gravity.START | Gravity.CENTER_VERTICAL); break;
        }
    }

    private void saveCell(int r, int c) {
        Map<String, Object> cellObj = new HashMap<>();
        cellObj.put("v", cells[r][c]);
        cellObj.put("b", boldMap[r][c]);
        cellObj.put("i", italicMap[r][c]);
        cellObj.put("a", alignMap[r][c]);

        db.collection("tables").document(tableId)
                .update("cells." + r + "_" + c, cellObj);
    }

    private TextView makeHeaderCell(String text, int width, int height, float textSizeSp) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        tv.setLayoutParams(lp);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(textSizeSp);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(Color.parseColor("#3C4043"));
        tv.setBackgroundResource(R.drawable.header_cell_border);
        int pad = Math.max(dpToPx(2), Math.min(dpToPx(4), width / 10));
        tv.setPadding(pad, 0, pad, 0);
        return tv;
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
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

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}