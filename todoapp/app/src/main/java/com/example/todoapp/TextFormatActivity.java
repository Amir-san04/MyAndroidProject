package com.example.todoapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.SeekBar;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class TextFormatActivity extends AppCompatActivity {

    EditText etInput;
    TextView tvPreview;
    boolean isBold      = false;
    boolean isItalic    = false;
    boolean isUnderline = false;
    int     currentColor = 0xFF1B1B1B;
    int     currentAlign = Gravity.START;

    // Лаунчер для получения цвета и выравнивания из ColorAlignActivity
    ActivityResultLauncher<Intent> formatLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    currentColor = result.getData().getIntExtra("color", 0xFF1B1B1B);
                    currentAlign = result.getData().getIntExtra("align", Gravity.START);
                    applyFormat();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_format);

        etInput   = findViewById(R.id.etInput);
        tvPreview = findViewById(R.id.tvPreview);

        Button btnBold      = findViewById(R.id.btnBold);
        Button btnItalic    = findViewById(R.id.btnItalic);
        Button btnUnderline = findViewById(R.id.btnUnderline);
        Button btnApply     = findViewById(R.id.btnApply);
        Button btnColorAlign = findViewById(R.id.btnColorAlign);
        SeekBar seekSize    = findViewById(R.id.seekSize);
        TextView tvSize     = findViewById(R.id.tvSize);

        // Жирный
        btnBold.setOnClickListener(v -> {
            isBold = !isBold;
            btnBold.setAlpha(isBold ? 1f : 0.5f);
            applyFormat();
        });

        // Курсив
        btnItalic.setOnClickListener(v -> {
            isItalic = !isItalic;
            btnItalic.setAlpha(isItalic ? 1f : 0.5f);
            applyFormat();
        });

        // Подчёркивание
        btnUnderline.setOnClickListener(v -> {
            isUnderline = !isUnderline;
            btnUnderline.setAlpha(isUnderline ? 1f : 0.5f);
            applyFormat();
        });

        // Применить текст из поля
        btnApply.setOnClickListener(v -> applyFormat());

        // Размер шрифта (12–48sp)
        seekSize.setMax(36);
        seekSize.setProgress(8); // старт 20sp
        tvSize.setText("20sp");
        seekSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int size = p + 12;
                tvSize.setText(size + "sp");
                tvPreview.setTextSize(size);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });




        // Кнопка назад
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void applyFormat() {
        String text = etInput.getText().toString();
        if (text.isEmpty()) text = "Пример текста для редактора";

        SpannableString spannable = new SpannableString(text);

        // Жирный + курсив
        int style = Typeface.NORMAL;
        if (isBold && isItalic) style = Typeface.BOLD_ITALIC;
        else if (isBold)        style = Typeface.BOLD;
        else if (isItalic)      style = Typeface.ITALIC;

        spannable.setSpan(new StyleSpan(style), 0, text.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Подчёркивание
        if (isUnderline) {
            spannable.setSpan(new UnderlineSpan(), 0, text.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvPreview.setText(spannable);
        tvPreview.setTextColor(currentColor);
        tvPreview.setGravity(currentAlign);
    }
}