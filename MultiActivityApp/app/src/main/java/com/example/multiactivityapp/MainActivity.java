package com.example.multiactivityapp;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // ── Экраны ──────────────────────────────────────────────────
    LinearLayout layoutHome, layoutSecond, layoutCalculator, layoutList;

    // ── Второй экран ─────────────────────────────────────────────
    TextView textGreeting;
    String currentName = "Гость";

    // ── Калькулятор ──────────────────────────────────────────────
    TextView tvExpression, tvResult;
    double firstNumber = 0, secondNumber = 0;
    String operator = "", currentInput = "";
    boolean isNewOp = true, justCalculated = false;

    // ── Список ───────────────────────────────────────────────────
    ArrayList<String> items = new ArrayList<>();
    CustomAdapter listAdapter;
    TextView tvCount;
    LinearLayout emptyState;
    ListView listView;

    int[] avatarColors = {
            0xFF6200EE, 0xFFE91E63, 0xFF00BCD4,
            0xFF4CAF50, 0xFFFF9800, 0xFF795548,
            0xFF607D8B, 0xFF9C27B0, 0xFFF44336
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_main);

        // Находим все экраны
        layoutHome       = findViewById(R.id.layoutHome);
        layoutSecond     = findViewById(R.id.layoutSecond);
        layoutCalculator = findViewById(R.id.layoutCalculator);
        layoutList       = findViewById(R.id.layoutList);

        setupHome();
        setupSecond();
        setupCalculator();
        setupList();
        setupBottomNav();

        showScreen(layoutHome);
    }

    // ── Переключение экранов ─────────────────────────────────────
    void showScreen(LinearLayout target) {
        layoutHome.setVisibility(View.GONE);
        layoutSecond.setVisibility(View.GONE);
        layoutCalculator.setVisibility(View.GONE);
        layoutList.setVisibility(View.GONE);
        target.setVisibility(View.VISIBLE);
    }

    // ════════════════════════════════════════════════════════════
    //  ГЛАВНЫЙ ЭКРАН
    // ════════════════════════════════════════════════════════════
    void setupHome() {
        EditText etName    = findViewById(R.id.etName);
        Button btnGoSecond = findViewById(R.id.btnGoSecond);

        btnGoSecond.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Введите имя!");
                return;
            }
            currentName = name;
            textGreeting.setText("Привет, " + name + "!");
            showScreen(layoutSecond);
        });
    }

    // ════════════════════════════════════════════════════════════
    //  ВТОРОЙ ЭКРАН
    // ════════════════════════════════════════════════════════════
    void setupSecond() {
        textGreeting = findViewById(R.id.textGreeting);
        textGreeting.setText("Привет, Гость!");

        findViewById(R.id.btnBackFromSecond).setOnClickListener(v -> showScreen(layoutHome));
    }

    // ════════════════════════════════════════════════════════════
    //  КАЛЬКУЛЯТОР
    // ════════════════════════════════════════════════════════════
    void setupCalculator() {
        tvExpression = findViewById(R.id.tvExpression);
        tvResult     = findViewById(R.id.tvResult);

        // Числовые кнопки
        int[] numIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };
        for (int id : numIds) {
            findViewById(id).setOnClickListener(v -> {
                String digit = ((Button) v).getText().toString();
                if (justCalculated) {
                    currentInput = ""; operator = "";
                    tvExpression.setText(""); justCalculated = false;
                }
                if (isNewOp) { currentInput = ""; isNewOp = false; }
                currentInput = currentInput.equals("0") ? digit : currentInput + digit;
                tvResult.setText(currentInput);
            });
        }

        // Точка
        findViewById(R.id.btnDot).setOnClickListener(v -> {
            if (isNewOp) { currentInput = "0"; isNewOp = false; }
            if (!currentInput.contains(".")) {
                if (currentInput.isEmpty()) currentInput = "0";
                currentInput += ".";
                tvResult.setText(currentInput);
            }
        });

        // Операции
        int[] opIds = {R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv};
        for (int id : opIds) {
            findViewById(id).setOnClickListener(v -> {
                String op = ((Button) v).getText().toString();
                if (!currentInput.isEmpty() && !isNewOp) {
                    if (!operator.isEmpty()) {
                        secondNumber = Double.parseDouble(currentInput);
                        double res = calculate(firstNumber, secondNumber, operator);
                        firstNumber = res;
                        tvResult.setText(formatResult(res));
                        currentInput = formatResult(res);
                    } else {
                        firstNumber = Double.parseDouble(currentInput);
                    }
                } else if (!currentInput.isEmpty()) {
                    firstNumber = Double.parseDouble(currentInput);
                }
                operator = op;
                tvExpression.setText(formatResult(firstNumber) + " " + op);
                isNewOp = true; justCalculated = false;
            });
        }

        // =
        findViewById(R.id.btnEqual).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !operator.isEmpty()) {
                secondNumber = Double.parseDouble(currentInput);
                if (operator.equals("÷") && secondNumber == 0) {
                    tvResult.setText("Ошибка");
                    currentInput = ""; operator = ""; isNewOp = true;
                    return;
                }
                double res = calculate(firstNumber, secondNumber, operator);
                tvExpression.setText(formatResult(firstNumber) + " " + operator + " " + currentInput + " =");
                tvResult.setText(formatResult(res));
                currentInput = formatResult(res);
                operator = ""; isNewOp = true; justCalculated = true;
            }
        });

        // +/-
        findViewById(R.id.btnSign).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !currentInput.equals("0")) {
                currentInput = currentInput.startsWith("-")
                        ? currentInput.substring(1) : "-" + currentInput;
                tvResult.setText(currentInput);
            }
        });

        // %
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                double val = Double.parseDouble(currentInput) / 100.0;
                currentInput = formatResult(val);
                tvResult.setText(currentInput);
            }
        });

        // AC
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            currentInput = ""; firstNumber = 0; secondNumber = 0;
            operator = ""; isNewOp = true; justCalculated = false;
            tvResult.setText("0"); tvExpression.setText("");
        });

        // ⌫
        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !isNewOp) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                tvResult.setText(currentInput.isEmpty() ? "0" : currentInput);
            }
        });

        findViewById(R.id.btnCalcBack).setOnClickListener(v -> showScreen(layoutHome));
    }

    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return a / b;
            default:  return b;
        }
    }

    private String formatResult(double val) {
        if (val == (long) val) return String.valueOf((long) val);
        return String.format("%.10f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // ════════════════════════════════════════════════════════════
    //  СПИСОК
    // ════════════════════════════════════════════════════════════
    void setupList() {
        listView   = findViewById(R.id.listView);
        EditText editItem = findViewById(R.id.editItem);
        Button btnAdd     = findViewById(R.id.btnAdd);
        tvCount           = findViewById(R.id.tvCount);
        emptyState        = findViewById(R.id.emptyState);

        listAdapter = new CustomAdapter();
        listView.setAdapter(listAdapter);
        updateEmpty();

        btnAdd.setOnClickListener(v -> addItem(editItem));

        editItem.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { addItem(editItem); return true; }
            return false;
        });

        listView.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, "✓  " + items.get(position), Toast.LENGTH_SHORT).show());

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle("Удалить элемент?")
                    .setMessage("\"" + items.get(position) + "\" будет удалён.")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        String removed = items.remove(position);
                        listAdapter.notifyDataSetChanged();
                        updateEmpty();
                        Toast.makeText(this, "Удалено: " + removed, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null).show();
            return true;
        });

        findViewById(R.id.btnListBack).setOnClickListener(v -> showScreen(layoutHome));
    }

    private void addItem(EditText editItem) {
        String text = editItem.getText().toString().trim();
        if (text.isEmpty()) { editItem.setError("Введите текст!"); return; }
        if (items.contains(text)) { editItem.setError("Уже существует!"); return; }
        items.add(text);
        listAdapter.notifyDataSetChanged();
        editItem.setText("");
        updateEmpty();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(editItem.getWindowToken(), 0);
        listView.post(() -> listView.setSelection(items.size() - 1));
    }

    private void updateEmpty() {
        boolean isEmpty = items.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        listView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        tvCount.setText(String.valueOf(items.size()));
    }

    class CustomAdapter extends ArrayAdapter<String> {
        CustomAdapter() { super(MainActivity.this, R.layout.list_item, items); }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null)
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item, parent, false);
            String item = items.get(position);
            TextView tvItem   = convertView.findViewById(R.id.tvItem);
            TextView tvAvatar = convertView.findViewById(R.id.tvAvatar);
            tvItem.setText(item);
            String letter = item.isEmpty() ? "?" : String.valueOf(item.charAt(0)).toUpperCase();
            tvAvatar.setText(letter);
            tvAvatar.setBackground(getDrawable(R.drawable.circle_primary_bg));
            tvAvatar.getBackground().setTint(avatarColors[position % avatarColors.length]);
            return convertView;
        }
    }

    // ════════════════════════════════════════════════════════════
    //  НИЖНЯЯ НАВИГАЦИЯ
    // ════════════════════════════════════════════════════════════
    void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_second) {
                textGreeting.setText("Привет, " + currentName + "!");
                showScreen(layoutSecond);
                return true;
            } else if (id == R.id.menu_third) {
                showScreen(layoutCalculator);
                return true;
            } else if (id == R.id.menu_fourth) {
                showScreen(layoutList);
                return true;
            }
            return false;
        });
    }

    // Кнопка "назад" на устройстве
    @Override
    public void onBackPressed() {
        if (layoutHome.getVisibility() != View.VISIBLE) {
            showScreen(layoutHome);
        } else {
            super.onBackPressed();
        }
    }
}