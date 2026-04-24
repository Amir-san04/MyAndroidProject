package com.example.todoapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.db.AppDatabase;
import com.example.todoapp.db.Task;

import java.util.Calendar;

public class NoteEditorActivity extends AppCompatActivity {

    EditText etText;
    TextView tvPreview, tvSize, tvDateTime, tvSelectedColor;
    SeekBar  seekSize;
    Button   btnPickDate, btnPickTime;
    Button   btnBold, btnItalic, btnUnderline;
    Button   btnAlignLeft, btnAlignCenter, btnAlignRight;
    Button   btnColorPicker;

    boolean isBold           = false;
    boolean isItalic         = false;
    boolean isUnderline      = false;
    int     currentColor     = 0xFF1B1B1B;
    String  currentColorName = "Чёрный";
    int     currentAlign     = Gravity.START;
    int     currentFontSize  = 16;
    String  selectedDate     = "";
    String  selectedTime     = "";

    final String[] colorNames  = {"Чёрный", "Красный", "Зелёный", "Синий", "Фиолетовый", "Оранжевый"};
    final int[]    colorValues = {0xFF1B1B1B, 0xFFE53935, 0xFF2E7D32, 0xFF1565C0, 0xFF6A1B9A, 0xFFE65100};

    // ID для контекстного меню
    final int CTX_COLOR_BLACK  = 1;
    final int CTX_COLOR_RED    = 2;
    final int CTX_COLOR_GREEN  = 3;
    final int CTX_COLOR_BLUE   = 4;
    final int CTX_SIZE_12      = 5;
    final int CTX_SIZE_16      = 6;
    final int CTX_SIZE_20      = 7;
    final int CTX_SIZE_24      = 8;
    final int CTX_SIZE_32      = 9;

    AppDatabase db;
    Task   task;
    String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        db       = AppDatabase.getInstance(this);
        category = getIntent().getStringExtra("category");
        int taskId = getIntent().getIntExtra("task_id", -1);

        etText          = findViewById(R.id.etNoteText);
        tvPreview       = findViewById(R.id.tvPreview);
        tvSize          = findViewById(R.id.tvSize);
        seekSize        = findViewById(R.id.seekSize);
        tvDateTime      = findViewById(R.id.tvDateTime);
        tvSelectedColor = findViewById(R.id.tvSelectedColor);
        btnPickDate     = findViewById(R.id.btnPickDate);
        btnPickTime     = findViewById(R.id.btnPickTime);
        btnBold         = findViewById(R.id.btnBold);
        btnItalic       = findViewById(R.id.btnItalic);
        btnUnderline    = findViewById(R.id.btnUnderline);
        btnAlignLeft    = findViewById(R.id.btnAlignLeft);
        btnAlignCenter  = findViewById(R.id.btnAlignCenter);
        btnAlignRight   = findViewById(R.id.btnAlignRight);
        btnColorPicker  = findViewById(R.id.btnColorPicker);

        // Регистрируем tvPreview для контекстного меню
        registerForContextMenu(tvPreview);

        if (taskId != -1) {
            task = db.taskDao().getById(taskId);
            if (task != null) {
                etText.setText(task.title);
                isBold          = task.bold;
                isItalic        = task.italic;
                isUnderline     = task.underline;
                currentColor    = task.textColor != 0 ? task.textColor : 0xFF1B1B1B;
                currentAlign    = task.align != 0 ? task.align : Gravity.START;
                currentFontSize = task.fontSize != 0 ? task.fontSize : 16;
                selectedDate    = task.date != null ? task.date : "";
                selectedTime    = task.time != null ? task.time : "";
                seekSize.setProgress(currentFontSize - 12);
                tvSize.setText(currentFontSize + "sp");
                updateDateTimeLabel();
                updateColorLabel();
            }
        }

        applyButtonStates();
        applyAlignButtons();
        updatePreview();

        btnBold.setOnClickListener(v -> { isBold = !isBold; applyButtonStates(); updatePreview(); });
        btnItalic.setOnClickListener(v -> { isItalic = !isItalic; applyButtonStates(); updatePreview(); });
        btnUnderline.setOnClickListener(v -> { isUnderline = !isUnderline; applyButtonStates(); updatePreview(); });

        seekSize.setMax(36);
        seekSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                currentFontSize = p + 12;
                tvSize.setText(currentFontSize + "sp");
                tvPreview.setTextSize(currentFontSize);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        btnColorPicker.setOnClickListener(v ->
                Toast.makeText(this, "Удерживайте для выбора цвета", Toast.LENGTH_SHORT).show());
        btnColorPicker.setOnLongClickListener(v -> { showColorDialog(); return true; });

        btnAlignLeft.setOnClickListener(v -> { currentAlign = Gravity.START; applyAlignButtons(); updatePreview(); });
        btnAlignCenter.setOnClickListener(v -> { currentAlign = Gravity.CENTER; applyAlignButtons(); updatePreview(); });
        btnAlignRight.setOnClickListener(v -> { currentAlign = Gravity.END; applyAlignButtons(); updatePreview(); });

        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        selectedDate = String.format("%02d.%02d.%04d", day, month + 1, year);
                        updateDateTimeLabel();
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this,
                    (view, hour, minute) -> {
                        selectedTime = String.format("%02d:%02d", hour, minute);
                        updateDateTimeLabel();
                    },
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
            ).show();
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> saveTask(true));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    // ===== КОНТЕКСТНОЕ МЕНЮ на tvPreview =====

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        if (v.getId() == R.id.tvPreview) {
            menu.setHeaderTitle("Форматирование текста");

            // Группа 0 — цвет текста
            menu.add(0, CTX_COLOR_BLACK, 0, "⬛ Чёрный");
            menu.add(0, CTX_COLOR_RED,   1, "🟥 Красный");
            menu.add(0, CTX_COLOR_GREEN, 2, "🟩 Зелёный");
            menu.add(0, CTX_COLOR_BLUE,  3, "🟦 Синий");

            // Группа 1 — размер шрифта
            menu.add(1, CTX_SIZE_12, 4, "Размер 12sp");
            menu.add(1, CTX_SIZE_16, 5, "Размер 16sp");
            menu.add(1, CTX_SIZE_20, 6, "Размер 20sp");
            menu.add(1, CTX_SIZE_24, 7, "Размер 24sp");
            menu.add(1, CTX_SIZE_32, 8, "Размер 32sp");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Цвет
        if (id == CTX_COLOR_BLACK) {
            currentColor = 0xFF1B1B1B; currentColorName = "Чёрный";
            updateColorLabel(); updatePreview();
        } else if (id == CTX_COLOR_RED) {
            currentColor = 0xFFE53935; currentColorName = "Красный";
            updateColorLabel(); updatePreview();
        } else if (id == CTX_COLOR_GREEN) {
            currentColor = 0xFF2E7D32; currentColorName = "Зелёный";
            updateColorLabel(); updatePreview();
        } else if (id == CTX_COLOR_BLUE) {
            currentColor = 0xFF1565C0; currentColorName = "Синий";
            updateColorLabel(); updatePreview();

            // Размер
        } else if (id == CTX_SIZE_12) {
            setFontSize(12);
        } else if (id == CTX_SIZE_16) {
            setFontSize(16);
        } else if (id == CTX_SIZE_20) {
            setFontSize(20);
        } else if (id == CTX_SIZE_24) {
            setFontSize(24);
        } else if (id == CTX_SIZE_32) {
            setFontSize(32);
        }

        return super.onContextItemSelected(item);
    }

    private void setFontSize(int size) {
        currentFontSize = size;
        seekSize.setProgress(size - 12);
        tvSize.setText(size + "sp");
        tvPreview.setTextSize(size);
    }

    // ===== OPTIONS MENU (как в Word) =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_editor, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Файл
        if (id == R.id.menu_save) {
            saveTask(true);
        } else if (id == R.id.menu_save_as) {
            saveAs();
        } else if (id == R.id.menu_exit) {
            finish();

            // Правка
        } else if (id == R.id.menu_cut) {
            String text = etText.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager cb = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cb.setPrimaryClip(ClipData.newPlainText("cut", text));
                etText.setText("");
                Toast.makeText(this, "Вырезано", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.menu_copy) {
            String text = etText.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager cb = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cb.setPrimaryClip(ClipData.newPlainText("copy", text));
                Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.menu_paste) {
            ClipboardManager cb = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cb.hasPrimaryClip()) {
                etText.append(cb.getPrimaryClip().getItemAt(0).getText().toString());
                Toast.makeText(this, "Вставлено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Буфер пуст", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.menu_select_all) {
            etText.selectAll();
        } else if (id == R.id.menu_clear) {
            etText.setText("");

            // Формат
        } else if (id == R.id.menu_bold) {
            isBold = !isBold; applyButtonStates(); updatePreview();
            Toast.makeText(this, isBold ? "Жирный включён" : "Жирный выключен", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_italic) {
            isItalic = !isItalic; applyButtonStates(); updatePreview();
            Toast.makeText(this, isItalic ? "Курсив включён" : "Курсив выключен", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_underline) {
            isUnderline = !isUnderline; applyButtonStates(); updatePreview();
            Toast.makeText(this, isUnderline ? "Подчёрк включён" : "Подчёрк выключен", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_color) {
            showColorDialog();
        } else if (id == R.id.menu_align_left) {
            currentAlign = Gravity.START; applyAlignButtons(); updatePreview();
        } else if (id == R.id.menu_align_center) {
            currentAlign = Gravity.CENTER; applyAlignButtons(); updatePreview();
        } else if (id == R.id.menu_align_right) {
            currentAlign = Gravity.END; applyAlignButtons(); updatePreview();
        }

        return super.onOptionsItemSelected(item);
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ =====

    private void saveTask(boolean closeAfter) {
        String text = etText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Введите текст заметки!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (task == null) {
            task = new Task();
            task.category = category;
            task.done     = false;
        }
        task.title     = text;
        task.bold      = isBold;
        task.italic    = isItalic;
        task.underline = isUnderline;
        task.textColor = currentColor;
        task.fontSize  = currentFontSize;
        task.align     = currentAlign;
        task.date      = selectedDate;
        task.time      = selectedTime;

        if (task.id == 0) db.taskDao().insert(task);
        else              db.taskDao().update(task);

        Toast.makeText(this, "Сохранено!", Toast.LENGTH_SHORT).show();
        if (closeAfter) finish();
    }

    private void saveAs() {
        String text = etText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Введите текст!", Toast.LENGTH_SHORT).show();
            return;
        }
        Task copy      = new Task();
        copy.category  = category;
        copy.done      = false;
        copy.title     = text + " (копия)";
        copy.bold      = isBold;
        copy.italic    = isItalic;
        copy.underline = isUnderline;
        copy.textColor = currentColor;
        copy.fontSize  = currentFontSize;
        copy.align     = currentAlign;
        copy.date      = selectedDate;
        copy.time      = selectedTime;
        db.taskDao().insert(copy);
        Toast.makeText(this, "Сохранено как копия!", Toast.LENGTH_SHORT).show();
    }

    private void showColorDialog() {
        android.widget.ArrayAdapter<String> adapter =
                new android.widget.ArrayAdapter<String>(this,
                        android.R.layout.select_dialog_item, colorNames) {
                    @Override
                    public android.view.View getView(int position, android.view.View convertView,
                                                     android.view.ViewGroup parent) {
                        android.view.View view = super.getView(position, convertView, parent);
                        TextView tv = view.findViewById(android.R.id.text1);
                        tv.setText("● " + colorNames[position]);
                        tv.setTextColor(colorValues[position]);
                        tv.setTextSize(17f);
                        return view;
                    }
                };

        new AlertDialog.Builder(this)
                .setTitle("🎨 Выберите цвет текста")
                .setAdapter(adapter, (dialog, which) -> {
                    currentColor     = colorValues[which];
                    currentColorName = colorNames[which];
                    updateColorLabel();
                    updatePreview();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void updateColorLabel() {
        tvSelectedColor.setText("● Выбран: " + currentColorName);
        tvSelectedColor.setTextColor(currentColor);
        btnColorPicker.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(currentColor));
    }

    private void applyButtonStates() {
        btnBold.setAlpha(isBold ? 1f : 0.4f);
        btnItalic.setAlpha(isItalic ? 1f : 0.4f);
        btnUnderline.setAlpha(isUnderline ? 1f : 0.4f);
    }

    private void applyAlignButtons() {
        btnAlignLeft.setAlpha(currentAlign == Gravity.START ? 1f : 0.4f);
        btnAlignCenter.setAlpha(currentAlign == Gravity.CENTER ? 1f : 0.4f);
        btnAlignRight.setAlpha(currentAlign == Gravity.END ? 1f : 0.4f);
    }

    private void updateDateTimeLabel() {
        String d = selectedDate.isEmpty() ? "не выбрана" : selectedDate;
        String t = selectedTime.isEmpty() ? "не выбрано" : selectedTime;
        tvDateTime.setText("📅 " + d + "   🕐 " + t);
    }

    private void updatePreview() {
        String text = etText.getText().toString();
        if (text.isEmpty()) text = "Предпросмотр текста заметки";

        SpannableString span = new SpannableString(text);
        int style = Typeface.NORMAL;
        if (isBold && isItalic) style = Typeface.BOLD_ITALIC;
        else if (isBold)        style = Typeface.BOLD;
        else if (isItalic)      style = Typeface.ITALIC;

        span.setSpan(new StyleSpan(style), 0, text.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (isUnderline) {
            span.setSpan(new UnderlineSpan(), 0, text.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvPreview.setText(span);
        tvPreview.setTextColor(currentColor);
        tvPreview.setGravity(currentAlign);
        tvPreview.setTextSize(currentFontSize);
    }
}