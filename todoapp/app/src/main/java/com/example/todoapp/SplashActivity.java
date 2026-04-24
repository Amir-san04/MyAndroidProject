package com.example.todoapp;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Полноэкранный режим
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_splash);

        View       iconContainer = findViewById(R.id.iconContainer);
        TextView   tvAppName     = findViewById(R.id.tvAppName);
        TextView   tvSubtitle    = findViewById(R.id.tvSubtitle);
        TextView   tvVersion     = findViewById(R.id.tvVersion);
        ProgressBar progressBar  = findViewById(R.id.progressBar);

        // --- Иконка: влетает сверху + пружина ---
        ObjectAnimator iconAlpha  = ObjectAnimator.ofFloat(iconContainer, "alpha",  0f, 1f);
        ObjectAnimator iconScaleX = ObjectAnimator.ofFloat(iconContainer, "scaleX", 0f, 1f);
        ObjectAnimator iconScaleY = ObjectAnimator.ofFloat(iconContainer, "scaleY", 0f, 1f);
        ObjectAnimator iconTransY = ObjectAnimator.ofFloat(iconContainer, "translationY", -80f, 0f);
        AnimatorSet iconAnim = new AnimatorSet();
        iconAnim.playTogether(iconAlpha, iconScaleX, iconScaleY, iconTransY);
        iconAnim.setDuration(700);
        iconAnim.setInterpolator(new OvershootInterpolator(1.5f));

        // --- Название: снизу вверх ---
        ObjectAnimator nameAlpha  = ObjectAnimator.ofFloat(tvAppName, "alpha",       0f, 1f);
        ObjectAnimator nameTransY = ObjectAnimator.ofFloat(tvAppName, "translationY", 40f, 0f);
        AnimatorSet nameAnim = new AnimatorSet();
        nameAnim.playTogether(nameAlpha, nameTransY);
        nameAnim.setDuration(500);
        nameAnim.setStartDelay(500);
        nameAnim.setInterpolator(new DecelerateInterpolator());

        // --- Подзаголовок ---
        ObjectAnimator subAlpha  = ObjectAnimator.ofFloat(tvSubtitle, "alpha",       0f, 1f);
        ObjectAnimator subTransY = ObjectAnimator.ofFloat(tvSubtitle, "translationY", 30f, 0f);
        AnimatorSet subAnim = new AnimatorSet();
        subAnim.playTogether(subAlpha, subTransY);
        subAnim.setDuration(400);
        subAnim.setStartDelay(750);
        subAnim.setInterpolator(new DecelerateInterpolator());

        // --- Версия + прогресс-бар ---
        ObjectAnimator versionAlpha  = ObjectAnimator.ofFloat(tvVersion,   "alpha", 0f, 1f);
        ObjectAnimator progressAlpha = ObjectAnimator.ofFloat(progressBar, "alpha", 0f, 1f);
        AnimatorSet bottomAnim = new AnimatorSet();
        bottomAnim.playTogether(versionAlpha, progressAlpha);
        bottomAnim.setDuration(400);
        bottomAnim.setStartDelay(1000);

        // --- Запускаем всё ---
        AnimatorSet fullAnim = new AnimatorSet();
        fullAnim.playTogether(iconAnim, nameAnim, subAnim, bottomAnim);
        fullAnim.start();

        // --- Переход на MainActivity через 2.5 секунды ---
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}