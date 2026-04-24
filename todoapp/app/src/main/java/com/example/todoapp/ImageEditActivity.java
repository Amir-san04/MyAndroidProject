package com.example.todoapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class ImageEditActivity extends AppCompatActivity {

    ImageView ivImage;
    Bitmap originalBitmap;
    Bitmap currentBitmap;

    ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    try {
                        originalBitmap = MediaStore.Images.Media
                                .getBitmap(getContentResolver(), uri);
                        currentBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);
                        ivImage.setImageBitmap(currentBitmap);
                    } catch (Exception e) {
                        Toast.makeText(this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_edit);

        ivImage = findViewById(R.id.ivImage);

        // Выбрать изображение из галереи
        findViewById(R.id.btnPickImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        // Обрезать — берём центральную квадратную часть
        findViewById(R.id.btnCrop).setOnClickListener(v -> {
            if (currentBitmap == null) { showNoImage(); return; }
            int w = currentBitmap.getWidth();
            int h = currentBitmap.getHeight();
            int side = Math.min(w, h);
            currentBitmap = Bitmap.createBitmap(currentBitmap,
                    (w - side) / 2, (h - side) / 2, side, side);
            ivImage.setImageBitmap(currentBitmap);
        });

        // Сжать — уменьшить до 50%
        findViewById(R.id.btnShrink).setOnClickListener(v -> {
            if (currentBitmap == null) { showNoImage(); return; }
            currentBitmap = Bitmap.createScaledBitmap(
                    currentBitmap,
                    currentBitmap.getWidth() / 2,
                    currentBitmap.getHeight() / 2,
                    true);
            ivImage.setImageBitmap(currentBitmap);
        });

        // Растянуть — увеличить до 150%
        findViewById(R.id.btnStretch).setOnClickListener(v -> {
            if (currentBitmap == null) { showNoImage(); return; }
            currentBitmap = Bitmap.createScaledBitmap(
                    currentBitmap,
                    (int)(currentBitmap.getWidth() * 1.5f),
                    (int)(currentBitmap.getHeight() * 1.5f),
                    true);
            ivImage.setImageBitmap(currentBitmap);
        });

        // Сбросить
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            if (originalBitmap == null) { showNoImage(); return; }
            currentBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);
            ivImage.setImageBitmap(currentBitmap);
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void showNoImage() {
        Toast.makeText(this, "Сначала выберите изображение!", Toast.LENGTH_SHORT).show();
    }
}