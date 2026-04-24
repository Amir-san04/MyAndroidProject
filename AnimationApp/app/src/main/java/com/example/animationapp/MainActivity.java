package com.example.animationapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // ─────────────────────────────────────────────
    //  Интерполяторы
    // ─────────────────────────────────────────────
    private static final PathInterpolator  EASE_IN_OUT   = new PathInterpolator(0.42f, 0f, 0.58f, 1f);
    private static final PathInterpolator  EASE_OUT_BACK = new PathInterpolator(0.34f, 1.56f, 0.64f, 1f);
    private static final PathInterpolator  EASE_IN       = new PathInterpolator(0.55f, 0f, 1f, 0.45f);
    private static final DecelerateInterpolator DECEL    = new DecelerateInterpolator(3f);

    // ─────────────────────────────────────────────
    //  Ресурсы [0=Камень, 1=Ножницы, 2=Бумага]
    // ─────────────────────────────────────────────
    private static final int[] DRAWABLES = {
            R.drawable.rock,
            R.drawable.scissors,
            R.drawable.paper
    };

    // ─────────────────────────────────────────────
    //  Views
    // ─────────────────────────────────────────────
    private ImageView   imgLeft, imgRight;
    private ImageView   smileLeft, smileRight;
    private TextView    tvStatus;
    private Button      btnStart;
    private FrameLayout circleLeft, circleRight;

    // ─────────────────────────────────────────────
    //  Состояние
    // ─────────────────────────────────────────────
    private boolean      isAnimating = false;
    private final Random rnd         = new Random();

    // Активные ValueAnimator-ы вращения (чтобы можно было остановить)
    private ValueAnimator spinAnimLeft, spinAnimRight;

    // ════════════════════════════════════════════
    //  onCreate
    // ════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupButtons();
        setInitialState();
    }

    private void bindViews() {
        imgLeft     = findViewById(R.id.imgLeft);
        imgRight    = findViewById(R.id.imgRight);
        smileLeft   = findViewById(R.id.smileLeft);
        smileRight  = findViewById(R.id.smileRight);
        tvStatus    = findViewById(R.id.tvStatus);
        btnStart    = findViewById(R.id.btnStart);
        circleLeft  = findViewById(R.id.circleLeft);
        circleRight = findViewById(R.id.circleRight);
    }

    private void setInitialState() {
        imgLeft.setImageResource(R.drawable.rock);
        imgRight.setImageResource(R.drawable.rock);
        imgLeft.setAlpha(1f);     imgRight.setAlpha(1f);
        imgLeft.setRotation(0f);  imgRight.setRotation(0f);
        imgLeft.setScaleX(1f);    imgLeft.setScaleY(1f);
        imgRight.setScaleX(1f);   imgRight.setScaleY(1f);

        smileLeft.setAlpha(0f);   smileRight.setAlpha(0f);
        smileLeft.setScaleX(0f);  smileLeft.setScaleY(0f);
        smileRight.setScaleX(0f); smileRight.setScaleY(0f);

        circleLeft.setAlpha(1f);  circleRight.setAlpha(1f);

        tvStatus.setText("Нажми СТАРТ");
        btnStart.setEnabled(true);
    }

    private void setupButtons() {
        btnStart.setOnClickListener(v -> {
            if (!isAnimating) startGame();
        });
    }

    // ════════════════════════════════════════════
    //  Старт игры
    // ════════════════════════════════════════════

    private void startGame() {
        isAnimating = true;
        btnStart.setEnabled(false);
        tvStatus.setText("...");

        final int resultLeft  = rnd.nextInt(3);
        final int resultRight = rnd.nextInt(3);

        spinAndStop(imgLeft,  resultLeft,  true,  resultLeft, resultRight);
        spinAndStop(imgRight, resultRight, false, resultLeft, resultRight);
    }

    // ════════════════════════════════════════════
    //  КРУГОВОЕ ВРАЩЕНИЕ по часовой стрелке
    //
    //  Фаза 1 (быстрая): много полных оборотов за фиксированное время,
    //                    LinearInterpolator → равномерно быстро.
    //  Фаза 2 (торможение): ещё несколько оборотов, DecelerateInterpolator
    //                        → плавно замедляется до нуля.
    //
    //  Картинка меняется каждые 180° — в момент когда она "вверх ногами"
    //  (rotation % 360 ≈ 180), что выглядит естественно при смене.
    // ════════════════════════════════════════════

    private void spinAndStop(ImageView img, int finalResult,
                             boolean isLeft, int rL, int rR) {

        // ── Фаза 1: быстрое вращение ──
        // 8 полных оборотов за 1600ms, LinearInterpolator
        final float FAST_ROTATIONS = 8f;
        final long  FAST_DURATION  = 1600;

        // Отслеживаем угол для смены картинки
        final float[] lastSwapAngle = { 0f };

        ValueAnimator fastAnim = ValueAnimator.ofFloat(0f, 360f * FAST_ROTATIONS);
        fastAnim.setDuration(FAST_DURATION);
        fastAnim.setInterpolator(new LinearInterpolator());

        fastAnim.addUpdateListener(anim -> {
            float angle = (float) anim.getAnimatedValue();
            img.setRotation(angle % 360f);

            // Меняем картинку каждые 180° (когда рисунок "вверх ногами")
            float normalised = angle % 360f;
            float prev       = lastSwapAngle[0] % 360f;
            if (crossed(prev, normalised, 180f)) {
                img.setImageResource(DRAWABLES[rnd.nextInt(3)]);
            }
            lastSwapAngle[0] = angle;
        });

        fastAnim.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                // ── Фаза 2: торможение ──
                // Ещё 3 полных оборота + довернуть до 0°, DecelerateInterpolator
                float currentAngle = img.getRotation(); // 0..360

                // Считаем сколько нужно довернуть чтобы встать ровно на 0°
                // (кратно 360 + остаток до 0°)
                float toAdd = (360f - currentAngle) % 360f;
                // Добавим ещё 3 полных оборота для эффекта торможения
                float slowTotal = 360f * 3f + toAdd;

                final float[] lastSlow = { 0f };

                ValueAnimator slowAnim = ValueAnimator.ofFloat(0f, slowTotal);
                slowAnim.setDuration(2200);
                slowAnim.setInterpolator(DECEL);

                slowAnim.addUpdateListener(anim2 -> {
                    float delta = (float) anim2.getAnimatedValue() - lastSlow[0];
                    float cur   = img.getRotation();
                    float next  = (cur + delta) % 360f;

                    // Меняем картинку при прохождении 180° — но на последних
                    // 540° (1.5 оборота) фиксируем финальный результат
                    float elapsed = (float) anim2.getAnimatedFraction();
                    if (elapsed < 0.6f) {
                        if (crossed(cur % 360f, next < 0 ? next + 360f : next, 180f)) {
                            img.setImageResource(DRAWABLES[rnd.nextInt(3)]);
                        }
                    } else {
                        // Последние обороты — показываем финальный результат
                        img.setImageResource(DRAWABLES[finalResult]);
                    }

                    img.setRotation(next < 0 ? next + 360f : next);
                    lastSlow[0] = (float) anim2.getAnimatedValue();
                });

                slowAnim.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator a) {
                        // Выровнять точно в 0°, зафиксировать финальную картинку
                        img.setRotation(0f);
                        img.setImageResource(DRAWABLES[finalResult]);

                        if (isLeft) {
                            // Левый закончил — ждём правый (небольшой буфер) и показываем результат
                            img.postDelayed(() -> showResult(rL, rR), 150);
                        }
                    }
                });

                slowAnim.start();
            }
        });

        fastAnim.start();
    }

    /**
     * Возвращает true если угол прошёл через target при движении от prev к cur
     * (по часовой стрелке, значения 0..360).
     */
    private boolean crossed(float prev, float cur, float target) {
        if (cur >= prev) {
            return prev < target && cur >= target;
        } else {
            // Переход через 0/360
            return prev < target || cur >= target;
        }
    }

    // ════════════════════════════════════════════
    //  Результат
    // ════════════════════════════════════════════

    private void showResult(int left, int right) {
        int winner;
        if (left == right) {
            winner = 2;
        } else if ((left == 0 && right == 1) ||
                (left == 1 && right == 2) ||
                (left == 2 && right == 0)) {
            winner = 0; // левый победил
        } else {
            winner = 1; // правый победил
        }

        if (winner == 2) {
            tvStatus.setText("🤝 НИЧЬЯ!");
            pulseView(imgLeft);
            pulseView(imgRight);
            imgLeft.postDelayed(this::finishRound, 2400);
            return;
        }

        ImageView   loserImg    = (winner == 0) ? imgRight : imgLeft;
        FrameLayout loserCircle = (winner == 0) ? circleRight : circleLeft;
        ImageView   winnerImg   = (winner == 0) ? imgLeft   : imgRight;
        ImageView   winnerSmile = (winner == 0) ? smileLeft : smileRight;

        fadeLoserAndShowSmile(loserImg, loserCircle, winnerImg, winnerSmile);
    }

    // ─────────────────────────────────────────────
    //  Проигравший затухает → smile появляется
    //  поверх победителя (наложение слоёв)
    // ─────────────────────────────────────────────

    private void fadeLoserAndShowSmile(ImageView loserImg, FrameLayout loserCircle,
                                       ImageView winnerImg, ImageView winnerSmile) {

        // Проигравший: картинка и круг тухнут
        ObjectAnimator fadeLoserImg  = ObjectAnimator.ofFloat(loserImg,    "alpha", 1f, 0f);
        ObjectAnimator fadeLoserCirc = ObjectAnimator.ofFloat(loserCircle, "alpha", 1f, 0.12f);
        fadeLoserImg.setDuration(800);
        fadeLoserCirc.setDuration(800);
        fadeLoserImg.setInterpolator(EASE_IN);
        fadeLoserCirc.setInterpolator(EASE_IN);

        // Победитель: рука тускнеет (останется под smile)
        ObjectAnimator dimWinner = ObjectAnimator.ofFloat(winnerImg, "alpha", 1f, 0.3f);
        dimWinner.setDuration(800);
        dimWinner.setInterpolator(EASE_IN);

        AnimatorSet phase1 = new AnimatorSet();
        phase1.playTogether(fadeLoserImg, fadeLoserCirc, dimWinner);

        phase1.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {

                // Smile появляется ПОВЕРХ руки победителя
                winnerSmile.setScaleX(0.1f);
                winnerSmile.setScaleY(0.1f);
                winnerSmile.setAlpha(0f);
                winnerSmile.setRotation(-20f);

                ObjectAnimator sAlpha  = ObjectAnimator.ofFloat(winnerSmile, "alpha",    0f,    1f);
                ObjectAnimator sScaleX = ObjectAnimator.ofFloat(winnerSmile, "scaleX",   0.1f,  1f);
                ObjectAnimator sScaleY = ObjectAnimator.ofFloat(winnerSmile, "scaleY",   0.1f,  1f);
                ObjectAnimator sRot    = ObjectAnimator.ofFloat(winnerSmile, "rotation", -20f,  0f);
                sAlpha.setDuration(500);
                sScaleX.setDuration(500);
                sScaleY.setDuration(500);
                sRot.setDuration(500);
                sAlpha.setInterpolator(EASE_OUT_BACK);
                sScaleX.setInterpolator(EASE_OUT_BACK);
                sScaleY.setInterpolator(EASE_OUT_BACK);
                sRot.setInterpolator(EASE_OUT_BACK);

                AnimatorSet smileAppear = new AnimatorSet();
                smileAppear.playTogether(sAlpha, sScaleX, sScaleY, sRot);
                smileAppear.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator a) {
                        tvStatus.setText("🏆 ПОБЕДИТЕЛЬ!");
                        pulseView(winnerSmile);
                        winnerSmile.postDelayed(() -> finishRound(), 2200);
                    }
                });
                smileAppear.start();
            }
        });
        phase1.start();
    }

    private void pulseView(View v) {
        ObjectAnimator sX = ObjectAnimator.ofFloat(v, "scaleX", 1f, 1.28f, 1f);
        ObjectAnimator sY = ObjectAnimator.ofFloat(v, "scaleY", 1f, 1.28f, 1f);
        sX.setDuration(550); sY.setDuration(550);
        sX.setInterpolator(EASE_OUT_BACK);
        sY.setInterpolator(EASE_OUT_BACK);
        sX.setRepeatCount(2); sY.setRepeatCount(2);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sX, sY);
        set.start();
    }

    // ════════════════════════════════════════════
    //  Возврат к начальному состоянию
    // ════════════════════════════════════════════

    private void finishRound() {
        ObjectAnimator fL  = ObjectAnimator.ofFloat(circleLeft,  "alpha", circleLeft.getAlpha(),  1f);
        ObjectAnimator fR  = ObjectAnimator.ofFloat(circleRight, "alpha", circleRight.getAlpha(), 1f);
        ObjectAnimator hSL = ObjectAnimator.ofFloat(smileLeft,   "alpha", smileLeft.getAlpha(),   0f);
        ObjectAnimator hSR = ObjectAnimator.ofFloat(smileRight,  "alpha", smileRight.getAlpha(),  0f);
        fL.setDuration(500);  fR.setDuration(500);
        hSL.setDuration(400); hSR.setDuration(400);
        fL.setInterpolator(EASE_IN_OUT); fR.setInterpolator(EASE_IN_OUT);

        AnimatorSet restore = new AnimatorSet();
        restore.playTogether(fL, fR, hSL, hSR);
        restore.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                setInitialState();
                isAnimating = false;
            }
        });
        restore.start();
    }
}