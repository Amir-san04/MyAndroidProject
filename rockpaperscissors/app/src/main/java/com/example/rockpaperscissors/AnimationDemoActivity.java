package com.example.rockpaperscissors;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import static com.example.rockpaperscissors.MainActivity.*;

public class AnimationDemoActivity extends AppCompatActivity {

    // ──────────────────────────────────────────
    // Views
    // ──────────────────────────────────────────
    private TextView    tvDemoTitle, tvDemoDescription, tvApiLabel;
    private ImageView   ivDemoObject;
    private LinearLayout llExpandable, llSlidePanel;
    private CardView    btnPlay, btnReset;
    private TextView    btnBack;

    private int animType;
    private boolean isAnimating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animation_demo);

        animType = getIntent().getIntExtra(EXTRA_ANIM_TYPE, ANIM_OPACITY);

        bindViews();
        setupScreen();

        btnPlay.setOnClickListener(v -> { if (!isAnimating) runAnimation(); });
        btnReset.setOnClickListener(v -> resetAll());
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    // ──────────────────────────────────────────
    // Привязка views
    // ──────────────────────────────────────────
    private void bindViews() {
        tvDemoTitle       = findViewById(R.id.tvDemoTitle);
        tvDemoDescription = findViewById(R.id.tvDemoDescription);
        tvApiLabel        = findViewById(R.id.tvApiLabel);
        ivDemoObject      = findViewById(R.id.ivDemoObject);
        llExpandable      = findViewById(R.id.llExpandable);
        llSlidePanel      = findViewById(R.id.llSlidePanel);
        btnPlay           = findViewById(R.id.btnPlay);
        btnReset          = findViewById(R.id.btnReset);
        btnBack           = findViewById(R.id.btnBack);
    }

    // ──────────────────────────────────────────
    // Настройка экрана под выбранную анимацию
    // ──────────────────────────────────────────
    private void setupScreen() {
        switch (animType) {

            case ANIM_OPACITY:
                tvDemoTitle.setText("1. AnimatedOpacity");
                tvDemoDescription.setText("Объект плавно появляется (alpha 0→1), затем исчезает (1→0). Используется ViewPropertyAnimator.");
                tvApiLabel.setText("API: view.animate().alpha() — ViewPropertyAnimator");
                ivDemoObject.setVisibility(View.VISIBLE);
                ivDemoObject.setAlpha(0f);
                break;

            case ANIM_POSITION:
                tvDemoTitle.setText("2. AnimatedPosition");
                tvDemoDescription.setText("Объект движется по X и Y через ObjectAnimator. Использует DecelerateInterpolator для плавного торможения.");
                tvApiLabel.setText("API: ObjectAnimator.ofFloat(view, \"translationX\", ...)");
                ivDemoObject.setVisibility(View.VISIBLE);
                break;

            case ANIM_POSITION_TRANSITION:
                tvDemoTitle.setText("3. PositionTransition");
                tvDemoDescription.setText("Объект влетает со стороны через TranslateAnimation. Координаты задаются относительно родителя.");
                tvApiLabel.setText("API: new TranslateAnimation(fromX, toX, fromY, toY)");
                ivDemoObject.setVisibility(View.VISIBLE);
                ivDemoObject.setTranslationX(-500f);
                break;

            case ANIM_SLIDE:
                tvDemoTitle.setText("4. SlideTransition");
                tvDemoDescription.setText("Панель выезжает снизу через translationY. Интерполятор DecelerateInterpolator создаёт эффект «приземления».");
                tvApiLabel.setText("API: ObjectAnimator.ofFloat(view, \"translationY\", ...) + DecelerateInterpolator");
                ivDemoObject.setVisibility(View.GONE);
                llSlidePanel.setVisibility(View.INVISIBLE);
                break;

            case ANIM_SIZE:
                tvDemoTitle.setText("5. AnimatedSize");
                tvDemoDescription.setText("Размер объекта меняется через ValueAnimator, который обновляет LayoutParams на каждом кадре.");
                tvApiLabel.setText("API: ValueAnimator.ofInt(startSize, endSize) → layoutParams");
                ivDemoObject.setVisibility(View.VISIBLE);
                break;

            case ANIM_SCALE:
                tvDemoTitle.setText("6. ScaleTransition");
                tvDemoDescription.setText("Объект увеличивается и уменьшается через scaleX/scaleY. AnimatorSet запускает оба одновременно.");
                tvApiLabel.setText("API: ObjectAnimator(\"scaleX\") + ObjectAnimator(\"scaleY\") + AnimatorSet");
                ivDemoObject.setVisibility(View.VISIBLE);
                break;

            case ANIM_SIZE_TRANSITION:
                tvDemoTitle.setText("7. SizeTransition");
                tvDemoDescription.setText("Блок плавно раскрывается по высоте: height изменяется от 0 до WRAP_CONTENT через ValueAnimator.");
                tvApiLabel.setText("API: ValueAnimator.ofInt(0, targetHeight) → layoutParams.height");
                ivDemoObject.setVisibility(View.GONE);
                llExpandable.setVisibility(View.VISIBLE);
                llExpandable.getLayoutParams().height = 0;
                llExpandable.requestLayout();
                break;

            case ANIM_ROTATION:
                tvDemoTitle.setText("8. RotationTransition");
                tvDemoDescription.setText("Объект вращается на 360° через ObjectAnimator. Второй аниматор делает флип по Y (rotationY).");
                tvApiLabel.setText("API: ObjectAnimator.ofFloat(view, \"rotation\", 0f, 360f)");
                ivDemoObject.setVisibility(View.VISIBLE);
                break;
        }
    }

    // ──────────────────────────────────────────
    // Запуск нужной анимации
    // ──────────────────────────────────────────
    private void runAnimation() {
        isAnimating = true;
        switch (animType) {
            case ANIM_OPACITY:            runOpacity();            break;
            case ANIM_POSITION:           runPosition();           break;
            case ANIM_POSITION_TRANSITION:runPositionTransition(); break;
            case ANIM_SLIDE:              runSlide();              break;
            case ANIM_SIZE:               runAnimatedSize();       break;
            case ANIM_SCALE:              runScale();              break;
            case ANIM_SIZE_TRANSITION:    runSizeTransition();     break;
            case ANIM_ROTATION:           runRotation();           break;
        }
    }

    // ══════════════════════════════════════════
    // 1. AnimatedOpacity
    // Объект появляется (alpha 0→1), пауза, затем исчезает (1→0).
    // Используется ViewPropertyAnimator (.animate()).
    // ══════════════════════════════════════════
    private void runOpacity() {
        ivDemoObject.setAlpha(0f);
        ivDemoObject.setVisibility(View.VISIBLE);

        // Появление: alpha 0 → 1
        ivDemoObject.animate()
                .alpha(1f)
                .setDuration(800)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() ->
                        // Пауза 600ms → затем исчезновение: alpha 1 → 0
                        ivDemoObject.postDelayed(() ->
                                        ivDemoObject.animate()
                                                .alpha(0f)
                                                .setDuration(800)
                                                .withEndAction(() -> {
                                                    isAnimating = false;
                                                })
                                                .start()
                                , 600)
                )
                .start();
    }

    // ══════════════════════════════════════════
    // 2. AnimatedPosition
    // Объект движется по диагонали через ObjectAnimator.
    // AnimatorSet запускает X и Y одновременно.
    // ══════════════════════════════════════════
    private void runPosition() {
        ivDemoObject.setTranslationX(0f);
        ivDemoObject.setTranslationY(0f);

        // Движение вправо-вниз
        ObjectAnimator moveX = ObjectAnimator.ofFloat(ivDemoObject, "translationX", 0f, 160f);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(ivDemoObject, "translationY", 0f, 120f);
        moveX.setDuration(700);
        moveY.setDuration(700);
        moveX.setInterpolator(new DecelerateInterpolator());
        moveY.setInterpolator(new DecelerateInterpolator());

        // Движение обратно
        ObjectAnimator backX = ObjectAnimator.ofFloat(ivDemoObject, "translationX", 160f, 0f);
        ObjectAnimator backY = ObjectAnimator.ofFloat(ivDemoObject, "translationY", 120f, 0f);
        backX.setDuration(700);
        backY.setDuration(700);
        backX.setInterpolator(new BounceInterpolator());
        backY.setInterpolator(new BounceInterpolator());

        AnimatorSet goSet   = new AnimatorSet();
        AnimatorSet backSet = new AnimatorSet();
        goSet.playTogether(moveX, moveY);
        backSet.playTogether(backX, backY);

        AnimatorSet full = new AnimatorSet();
        full.playSequentially(goSet, backSet);
        full.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { isAnimating = false; }
        });
        full.start();
    }

    // ══════════════════════════════════════════
    // 3. PositionTransition
    // Объект влетает слева через TranslateAnimation.
    // setFillAfter(true) — объект остаётся на месте после анимации.
    // ══════════════════════════════════════════
    private void runPositionTransition() {
        ivDemoObject.setTranslationX(0f);

        // TranslateAnimation(fromXDelta, toXDelta, fromYDelta, toYDelta)
        // Влёт слева: -500px → 0
        TranslateAnimation flyIn = new TranslateAnimation(-500f, 0f, 0f, 0f);
        flyIn.setDuration(700);
        flyIn.setInterpolator(new OvershootInterpolator(1.5f));
        flyIn.setFillAfter(true);
        flyIn.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
            @Override public void onAnimationStart(android.view.animation.Animation a) {}
            @Override public void onAnimationRepeat(android.view.animation.Animation a) {}
            @Override public void onAnimationEnd(android.view.animation.Animation a) {
                // После влёта — улетаем вправо
                ivDemoObject.postDelayed(() -> {
                    TranslateAnimation flyOut = new TranslateAnimation(0f, 500f, 0f, 0f);
                    flyOut.setDuration(500);
                    flyOut.setInterpolator(new DecelerateInterpolator());
                    flyOut.setFillAfter(true);
                    flyOut.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
                        @Override public void onAnimationStart(android.view.animation.Animation a) {}
                        @Override public void onAnimationRepeat(android.view.animation.Animation a) {}
                        @Override public void onAnimationEnd(android.view.animation.Animation a) {
                            isAnimating = false;
                        }
                    });
                    ivDemoObject.startAnimation(flyOut);
                }, 500);
            }
        });
        ivDemoObject.startAnimation(flyIn);
    }

    // ══════════════════════════════════════════
    // 4. SlideTransition
    // Панель выезжает снизу: translationY от +height до 0.
    // DecelerateInterpolator даёт эффект "торможения у цели".
    // ══════════════════════════════════════════
    private void runSlide() {
        llSlidePanel.setVisibility(View.VISIBLE);
        llSlidePanel.post(() -> {
            float panelHeight = llSlidePanel.getHeight() + 50f;

            // Панель начинает ниже экрана
            llSlidePanel.setTranslationY(panelHeight);
            llSlidePanel.setAlpha(0f);

            // Выезд вверх
            ObjectAnimator slideUp = ObjectAnimator.ofFloat(llSlidePanel, "translationY", panelHeight, 0f);
            slideUp.setDuration(700);
            slideUp.setInterpolator(new DecelerateInterpolator(2f));

            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(llSlidePanel, "alpha", 0f, 1f);
            fadeIn.setDuration(400);

            AnimatorSet set = new AnimatorSet();
            set.playTogether(slideUp, fadeIn);
            set.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator a) {
                    // Через 1 секунду уезжает обратно вниз
                    llSlidePanel.postDelayed(() -> {
                        ObjectAnimator slideDown = ObjectAnimator.ofFloat(llSlidePanel, "translationY", 0f, panelHeight);
                        slideDown.setDuration(500);
                        slideDown.setInterpolator(new DecelerateInterpolator());
                        slideDown.addListener(new AnimatorListenerAdapter() {
                            @Override public void onAnimationEnd(Animator a2) {
                                llSlidePanel.setVisibility(View.INVISIBLE);
                                isAnimating = false;
                            }
                        });
                        slideDown.start();
                    }, 1000);
                }
            });
            set.start();
        });
    }

    // ══════════════════════════════════════════
    // 5. AnimatedSize
    // ValueAnimator изменяет width и height объекта через layoutParams.
    // Каждый кадр — обновление размера и requestLayout().
    // ══════════════════════════════════════════
    private void runAnimatedSize() {
        int startSize = dpToPx(96);
        int endSize   = dpToPx(180);

        // Увеличение
        ValueAnimator growAnimator = ValueAnimator.ofInt(startSize, endSize);
        growAnimator.setDuration(600);
        growAnimator.setInterpolator(new OvershootInterpolator(1.2f));
        growAnimator.addUpdateListener(animation -> {
            int size = (int) animation.getAnimatedValue();
            ViewGroup.LayoutParams params = ivDemoObject.getLayoutParams();
            params.width  = size;
            params.height = size;
            ivDemoObject.setLayoutParams(params);
        });

        // Уменьшение обратно
        ValueAnimator shrinkAnimator = ValueAnimator.ofInt(endSize, startSize);
        shrinkAnimator.setDuration(500);
        shrinkAnimator.setInterpolator(new DecelerateInterpolator());
        shrinkAnimator.addUpdateListener(animation -> {
            int size = (int) animation.getAnimatedValue();
            ViewGroup.LayoutParams params = ivDemoObject.getLayoutParams();
            params.width  = size;
            params.height = size;
            ivDemoObject.setLayoutParams(params);
        });
        shrinkAnimator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { isAnimating = false; }
        });

        AnimatorSet set = new AnimatorSet();
        set.playSequentially(growAnimator, shrinkAnimator);
        set.setStartDelay(100);
        set.start();
    }

    // ══════════════════════════════════════════
    // 6. ScaleTransition
    // ObjectAnimator меняет scaleX и scaleY одновременно.
    // AnimatorSet.playTogether() — синхронный запуск обоих аниматоров.
    // ══════════════════════════════════════════
    private void runScale() {
        ivDemoObject.setScaleX(1f);
        ivDemoObject.setScaleY(1f);

        // Увеличение до 2x
        ObjectAnimator scaleUpX   = ObjectAnimator.ofFloat(ivDemoObject, "scaleX", 1f, 2f);
        ObjectAnimator scaleUpY   = ObjectAnimator.ofFloat(ivDemoObject, "scaleY", 1f, 2f);
        // Уменьшение обратно
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(ivDemoObject, "scaleX", 2f, 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(ivDemoObject, "scaleY", 2f, 1f);

        scaleUpX.setDuration(500);
        scaleUpY.setDuration(500);
        scaleDownX.setDuration(400);
        scaleDownY.setDuration(400);

        scaleUpX.setInterpolator(new OvershootInterpolator(2f));
        scaleUpY.setInterpolator(new OvershootInterpolator(2f));
        scaleDownX.setInterpolator(new DecelerateInterpolator());
        scaleDownY.setInterpolator(new DecelerateInterpolator());

        AnimatorSet upSet   = new AnimatorSet();
        AnimatorSet downSet = new AnimatorSet();
        upSet.playTogether(scaleUpX, scaleUpY);
        downSet.playTogether(scaleDownX, scaleDownY);

        AnimatorSet full = new AnimatorSet();
        full.playSequentially(upSet, downSet);
        full.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { isAnimating = false; }
        });
        full.start();
    }

    // ══════════════════════════════════════════
    // 7. SizeTransition
    // Блок плавно раскрывается по высоте от 0 до WRAP_CONTENT.
    // ValueAnimator обновляет layoutParams.height на каждом кадре.
    // ══════════════════════════════════════════
    private void runSizeTransition() {
        llExpandable.setVisibility(View.VISIBLE);

        // Измеряем реальную высоту блока
        llExpandable.measure(
                View.MeasureSpec.makeMeasureSpec(llExpandable.getWidth(), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int targetHeight = llExpandable.getMeasuredHeight();

        // Начинаем с 0
        llExpandable.getLayoutParams().height = 0;
        llExpandable.requestLayout();

        // Открытие: 0 → targetHeight
        ValueAnimator expandAnimator = ValueAnimator.ofInt(0, targetHeight);
        expandAnimator.setDuration(600);
        expandAnimator.setInterpolator(new DecelerateInterpolator());
        expandAnimator.addUpdateListener(animation -> {
            llExpandable.getLayoutParams().height = (int) animation.getAnimatedValue();
            llExpandable.requestLayout();
        });
        expandAnimator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                // Восстанавливаем wrap_content
                llExpandable.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                llExpandable.requestLayout();

                // Через 1 сек — закрываем обратно
                llExpandable.postDelayed(() -> {
                    ValueAnimator collapseAnimator = ValueAnimator.ofInt(targetHeight, 0);
                    collapseAnimator.setDuration(500);
                    collapseAnimator.setInterpolator(new DecelerateInterpolator());
                    collapseAnimator.addUpdateListener(anim -> {
                        llExpandable.getLayoutParams().height = (int) anim.getAnimatedValue();
                        llExpandable.requestLayout();
                    });
                    collapseAnimator.addListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationEnd(Animator a2) {
                            llExpandable.setVisibility(View.GONE);
                            isAnimating = false;
                        }
                    });
                    collapseAnimator.start();
                }, 1000);
            }
        });
        expandAnimator.start();
    }

    // ══════════════════════════════════════════
    // 8. RotationTransition
    // ObjectAnimator вращает объект по оси Z (rotation) на 360°.
    // Второй аниматор делает flip по оси Y (rotationY).
    // AnimatorSet запускает их последовательно.
    // ══════════════════════════════════════════
    private void runRotation() {
        ivDemoObject.setRotation(0f);
        ivDemoObject.setRotationY(0f);

        // Вращение по Z: 0 → 360
        ObjectAnimator rotateZ = ObjectAnimator.ofFloat(ivDemoObject, "rotation", 0f, 360f);
        rotateZ.setDuration(700);
        rotateZ.setInterpolator(new DecelerateInterpolator());

        // Флип по Y: 0 → 180 → 360
        ObjectAnimator rotateY = ObjectAnimator.ofFloat(ivDemoObject, "rotationY", 0f, 360f);
        rotateY.setDuration(700);
        rotateY.setInterpolator(new DecelerateInterpolator());

        AnimatorSet set = new AnimatorSet();
        set.playSequentially(rotateZ, rotateY); // сначала Z, потом Y
        set.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                ivDemoObject.setRotation(0f);
                ivDemoObject.setRotationY(0f);
                isAnimating = false;
            }
        });
        set.start();
    }

    // ──────────────────────────────────────────
    // Сброс объекта в начальное состояние
    // ──────────────────────────────────────────
    private void resetAll() {
        isAnimating = false;
        ivDemoObject.animate().cancel();

        ivDemoObject.setAlpha(1f);
        ivDemoObject.setTranslationX(0f);
        ivDemoObject.setTranslationY(0f);
        ivDemoObject.setScaleX(1f);
        ivDemoObject.setScaleY(1f);
        ivDemoObject.setRotation(0f);
        ivDemoObject.setRotationY(0f);
        ivDemoObject.clearAnimation();

        // Сброс layoutParams размера
        ViewGroup.LayoutParams params = ivDemoObject.getLayoutParams();
        params.width  = dpToPx(96);
        params.height = dpToPx(96);
        ivDemoObject.setLayoutParams(params);

        // Сброс специфичных состояний
        switch (animType) {
            case ANIM_OPACITY:
                ivDemoObject.setAlpha(0f);
                break;
            case ANIM_POSITION_TRANSITION:
                ivDemoObject.setTranslationX(-500f);
                break;
            case ANIM_SLIDE:
                llSlidePanel.setVisibility(View.INVISIBLE);
                llSlidePanel.setAlpha(1f);
                llSlidePanel.setTranslationY(0f);
                break;
            case ANIM_SIZE_TRANSITION:
                llExpandable.setVisibility(View.GONE);
                llExpandable.getLayoutParams().height = 0;
                llExpandable.requestLayout();
                break;
        }
    }

    // dp → px
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}