package com.example.menustudentapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class EditorActivity extends AppCompatActivity {

    private EditText editor;
    private TextView tvSizeIndicator;
    private float currentScale = 1.0f;
    private String currentFileName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        editor          = findViewById(R.id.editor);
        tvSizeIndicator = findViewById(R.id.tvSizeIndicator);

        registerForContextMenu(editor);

        currentFileName = getIntent().getStringExtra("FILE_NAME");
        if (currentFileName != null) loadFile(currentFileName);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveFile());

        // Шрифт
        findViewById(R.id.btnBold).setOnClickListener(v ->
                applySpan(new StyleSpan(Typeface.BOLD)));
        findViewById(R.id.btnItalic).setOnClickListener(v ->
                applySpan(new StyleSpan(Typeface.ITALIC)));

        // Выравнивание
        findViewById(R.id.btnAlignLeft).setOnClickListener(v ->
                editor.setGravity(Gravity.TOP | Gravity.START));
        findViewById(R.id.btnAlignCenter).setOnClickListener(v ->
                editor.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        findViewById(R.id.btnAlignRight).setOnClickListener(v ->
                editor.setGravity(Gravity.TOP | Gravity.END));

        // Список / ориентация
        findViewById(R.id.btnBulletList).setOnClickListener(v ->
                editor.getText().insert(editor.getSelectionStart(), "\n • "));
        findViewById(R.id.btnVerticalText).setOnClickListener(v -> {
            if (editor.getRotation() == 0) {
                editor.setRotation(90);
                Toast.makeText(this, "Вертикальный режим", Toast.LENGTH_SHORT).show();
            } else {
                editor.setRotation(0);
                Toast.makeText(this, "Горизонтальный режим", Toast.LENGTH_SHORT).show();
            }
        });

        // Размер
        findViewById(R.id.btnIncreaseSize).setOnClickListener(v -> {
            currentScale += 0.1f;
            updateSizeIndicator();
            applySpan(new RelativeSizeSpan(1.1f));
        });
        findViewById(R.id.btnDecreaseSize).setOnClickListener(v -> {
            if (currentScale > 0.5f) {
                currentScale -= 0.1f;
                updateSizeIndicator();
                applySpan(new RelativeSizeSpan(0.9f));
            }
        });

        // 6 цветов
        findViewById(R.id.btnColorBlack).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#1B1B1B"))));
        findViewById(R.id.btnRed).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#E53935"))));
        findViewById(R.id.btnBlue).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#2B579A"))));
        findViewById(R.id.btnGreen).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#2E7D32"))));
        findViewById(R.id.btnPurple).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#6A1B9A"))));
        findViewById(R.id.btnOrange).setOnClickListener(v ->
                applySpan(new ForegroundColorSpan(Color.parseColor("#E65100"))));

        // Очистить форматирование
        findViewById(R.id.btnClearFormat).setOnClickListener(v -> {
            int start = editor.getSelectionStart();
            int end   = editor.getSelectionEnd();
            if (start != end) {
                Editable text = editor.getText();
                for (CharacterStyle span : text.getSpans(start, end, CharacterStyle.class))
                    text.removeSpan(span);
            }
        });
    }

    // ===== OPTIONS MENU =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_editor, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Файл
        if      (id == R.id.menu_save)    { saveFile(); }
        else if (id == R.id.menu_save_as) { saveAs(); }
        else if (id == R.id.menu_exit)    { finish(); }

        // Правка
        else if (id == R.id.menu_cut) {
            int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
            if (s != e) {
                getClipboard().setPrimaryClip(ClipData.newPlainText("cut",
                        editor.getText().subSequence(s, e)));
                editor.getText().delete(s, e);
            }
        } else if (id == R.id.menu_copy) {
            int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
            if (s != e) getClipboard().setPrimaryClip(
                    ClipData.newPlainText("copy", editor.getText().subSequence(s, e)));
        } else if (id == R.id.menu_paste) {
            if (getClipboard().hasPrimaryClip()) {
                int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
                editor.getText().replace(s, e,
                        getClipboard().getPrimaryClip().getItemAt(0).getText());
            }
        } else if (id == R.id.menu_select_all) { editor.selectAll(); }
        else if   (id == R.id.menu_clear)      { editor.setText(""); }

        // Формат
        else if (id == R.id.menu_bold)         { applySpan(new StyleSpan(Typeface.BOLD)); }
        else if (id == R.id.menu_italic)       { applySpan(new StyleSpan(Typeface.ITALIC)); }
        else if (id == R.id.menu_align_left)   { editor.setGravity(Gravity.TOP | Gravity.START); }
        else if (id == R.id.menu_align_center) { editor.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL); }
        else if (id == R.id.menu_align_right)  { editor.setGravity(Gravity.TOP | Gravity.END); }

        // Цвет
        else if (id == R.id.menu_color_black)  { applySpan(new ForegroundColorSpan(Color.parseColor("#1B1B1B"))); }
        else if (id == R.id.menu_color_red)    { applySpan(new ForegroundColorSpan(Color.RED)); }
        else if (id == R.id.menu_color_blue)   { applySpan(new ForegroundColorSpan(Color.parseColor("#2B579A"))); }
        else if (id == R.id.menu_color_green)  { applySpan(new ForegroundColorSpan(Color.parseColor("#2E7D32"))); }
        else if (id == R.id.menu_color_purple) { applySpan(new ForegroundColorSpan(Color.parseColor("#6A1B9A"))); }
        else if (id == R.id.menu_color_orange) { applySpan(new ForegroundColorSpan(Color.parseColor("#E65100"))); }

        // Размер
        else if (id == R.id.menu_size_xs)  { applyAbsoluteSize(10); }
        else if (id == R.id.menu_size_s)   { applyAbsoluteSize(12); }
        else if (id == R.id.menu_size_m)   { applyAbsoluteSize(14); }
        else if (id == R.id.menu_size_l)   { applyAbsoluteSize(18); }
        else if (id == R.id.menu_size_xl)  { applyAbsoluteSize(24); }
        else if (id == R.id.menu_size_xxl) { applyAbsoluteSize(32); }

        return super.onOptionsItemSelected(item);
    }

    // ===== КОНТЕКСТНОЕ МЕНЮ =====

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Действия с текстом");
        menu.add(0, 1, 0, "📋 Копировать");
        menu.add(0, 2, 0, "📌 Вставить");
        menu.add(0, 3, 0, "✂️ Удалить выделенное");
        menu.add(0, 4, 0, "☑️ Выделить всё");
        menu.add(0, 5, 0, "🗑️ Очистить всё");
        menu.add(0, 6, 0, "📊 Статистика");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int start = editor.getSelectionStart();
        int end   = editor.getSelectionEnd();
        Editable text = editor.getText();

        switch (item.getItemId()) {
            case 1:
                if (start != end) getClipboard().setPrimaryClip(
                        ClipData.newPlainText("text", text.subSequence(start, end)));
                return true;
            case 2:
                if (getClipboard().hasPrimaryClip()) {
                    CharSequence paste = getClipboard().getPrimaryClip().getItemAt(0).getText();
                    if (paste != null) text.replace(start, end, paste);
                }
                return true;
            case 3:
                if (start != end) text.delete(start, end);
                return true;
            case 4: editor.selectAll(); return true;
            case 5: editor.setText(""); return true;
            case 6:
                Toast.makeText(this,
                        "Символов: " + text.length() +
                                "\nСлов: " + text.toString().trim().split("\\s+").length,
                        Toast.LENGTH_SHORT).show();
                return true;
            default: return super.onContextItemSelected(item);
        }
    }

    // ===== ФАЙЛЫ =====

    private void saveFile() {
        String content = editor.getText().toString();
        if (currentFileName == null)
            currentFileName = "Document_" + System.currentTimeMillis() + ".txt";
        try (FileOutputStream fos = openFileOutput(currentFileName, MODE_PRIVATE)) {
            fos.write(content.getBytes());
            Toast.makeText(this, "Сохранено: " + currentFileName, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAs() {
        currentFileName = "Document_" + System.currentTimeMillis() + ".txt";
        saveFile();
    }

    private void loadFile(String fileName) {
        try (FileInputStream fis = openFileInput(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append("\n");
            editor.setText(sb.toString());
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
        }
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ =====

    private ClipboardManager getClipboard() {
        return (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
    }

    private void updateSizeIndicator() {
        tvSizeIndicator.setText(String.format("%.1f", currentScale * 14));
    }

    private void applySpan(Object span) {
        int start = editor.getSelectionStart();
        int end   = editor.getSelectionEnd();
        if (start != end)
            editor.getText().setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void applyAbsoluteSize(int sp) {
        int start = editor.getSelectionStart();
        int end   = editor.getSelectionEnd();
        if (start != end) {
            int px = (int)(sp * getResources().getDisplayMetrics().scaledDensity);
            editor.getText().setSpan(new AbsoluteSizeSpan(px), start, end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
}