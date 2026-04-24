package com.example.clicker;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Элементы интерфейса
    TextView mainText;
    ImageButton increaseBtn;
    ImageButton decreaseBtn;
    ImageButton resetBtn;
    ImageView customImage;

    // Счётчик нажатий
    private long score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Связываем переменные с элементами из XML
        mainText = findViewById(R.id.mainTxt);
        increaseBtn = findViewById(R.id.increaseBtn);
        decreaseBtn = findViewById(R.id.decreaseBtn);
        resetBtn = findViewById(R.id.resetBtn);
        customImage = findViewById(R.id.customImage);

        // ========== КНОПКА УВЕЛИЧИТЬ (с анимацией) ==========
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                score++;
                updateText();

                // Анимация пульсации (как в Facebook)
                animateButton(v);
            }
        });

        // ========== КНОПКА УМЕНЬШИТЬ (с анимацией) ==========
        decreaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (score > 0) {
                    score--;
                    updateText();

                    // Анимация пульсации
                    animateButton(v);
                } else {
                    Toast.makeText(MainActivity.this,
                            "Счётчик не может быть меньше 0",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ========== КНОПКА СБРОС (с анимацией вращения) ==========
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                score = 0;
                updateText();

                // Анимация вращения (как обновление)
                v.animate()
                        .rotation(360f)
                        .setDuration(300)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                v.setRotation(0f);
                            }
                        })
                        .start();

                Toast.makeText(MainActivity.this,
                        "Счётчик сброшен!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // ========== ГЛАВНАЯ КАРТИНКА (с анимацией) ==========
        customImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                score++;
                updateText();

                // Анимация увеличения
                animateButton(v);

                Toast.makeText(MainActivity.this,
                        "Клик по картинке! +1",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ========== МЕТОД ОБНОВЛЕНИЯ ТЕКСТА ==========
    private void updateText() {
        String text = "Кнопка нажата " + score + " " + getRaz(score);
        mainText.setText(text);
    }

    // ========== ПРАВИЛЬНОЕ СКЛОНЕНИЕ СЛОВА "РАЗ" ==========
    private String getRaz(long n) {
        // Для чисел 11-14 всегда "раз"
        if (n % 100 >= 11 && n % 100 <= 14) {
            return "раз";
        }

        // Проверяем последнюю цифру
        long lastDigit = n % 10;

        if (lastDigit == 1) {
            return "раз";   // 1 раз, 21 раз, 101 раз
        } else if (lastDigit >= 2 && lastDigit <= 4) {
            return "раза";  // 2 раза, 3 раза, 22 раза
        } else {
            return "раз";   // 0 раз, 5 раз, 10 раз
        }
    }

    // ========== МЕТОД АНИМАЦИИ КНОПКИ (КАК В FACEBOOK) ==========
    private void animateButton(View view) {
        view.animate()
                .scaleX(1.2f)   // Увеличиваем на 20%
                .scaleY(1.2f)
                .setDuration(100)   // Быстрое увеличение
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        view.animate()
                                .scaleX(1.0f)   // Возвращаем к нормальному размеру
                                .scaleY(1.0f)
                                .setDuration(100)
                                .start();
                    }
                })
                .start();
    }
}