package com.example.rockpaperscissors;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    // Константы — тип анимации, передаётся в AnimationDemoActivity через Intent
    public static final int ANIM_OPACITY            = 1;
    public static final int ANIM_POSITION           = 2;
    public static final int ANIM_POSITION_TRANSITION= 3;
    public static final int ANIM_SLIDE              = 4;
    public static final int ANIM_SIZE               = 5;
    public static final int ANIM_SCALE              = 6;
    public static final int ANIM_SIZE_TRANSITION    = 7;
    public static final int ANIM_ROTATION           = 8;

    public static final String EXTRA_ANIM_TYPE = "anim_type";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Привязка карточек и установка слушателей
        bindCard(R.id.cardOpacity,           ANIM_OPACITY);
        bindCard(R.id.cardPosition,          ANIM_POSITION);
        bindCard(R.id.cardPositionTransition,ANIM_POSITION_TRANSITION);
        bindCard(R.id.cardSlide,             ANIM_SLIDE);
        bindCard(R.id.cardAnimatedSize,      ANIM_SIZE);
        bindCard(R.id.cardScale,             ANIM_SCALE);
        bindCard(R.id.cardSizeTransition,    ANIM_SIZE_TRANSITION);
        bindCard(R.id.cardRotation,          ANIM_ROTATION);
    }

    // Универсальный метод — привязывает карточку к типу анимации
    private void bindCard(int cardId, int animType) {
        CardView card = findViewById(cardId);
        card.setOnClickListener(v -> openDemo(animType));
    }

    // Открывает экран демонстрации и передаёт тип анимации
    private void openDemo(int animType) {
        Intent intent = new Intent(this, AnimationDemoActivity.class);
        intent.putExtra(EXTRA_ANIM_TYPE, animType);
        startActivity(intent);
        // Плавный переход между экранами
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }
}