package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

public class dataPribadi extends AppCompatActivity {

    private View draggableCardContainer;
    private LanyardView lanyardCanvasView; // Menggunakan Custom View kita
    private float dX, dY;
    private SpringAnimation springX, springY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_pribadi);

        // Apply window insets
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Inisialisasi View
        draggableCardContainer = findViewById(R.id.draggable_card_container);
        lanyardCanvasView = findViewById(R.id.lanyard_canvas_view);

        // 2. Setup Posisi Awal Tali
        // Kita perlu menunggu sampai layout selesai digambar agar tahu posisi awal container
        draggableCardContainer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // Update posisi tali pertama kali saat aplikasi dibuka
                updateStrapPosition();
                // Hapus listener agar tidak boros resource
                draggableCardContainer.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });

        // 3. Setup Spring Animations
        springX = new SpringAnimation(draggableCardContainer, DynamicAnimation.TRANSLATION_X, 0f);
        springX.getSpring().setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        springX.getSpring().setStiffness(SpringForce.STIFFNESS_LOW);

        springY = new SpringAnimation(draggableCardContainer, DynamicAnimation.TRANSLATION_Y, 0f);
        springY.getSpring().setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        springY.getSpring().setStiffness(SpringForce.STIFFNESS_LOW);

        // PENTING: Update gambar tali saat animasi membal (Spring) berjalan
        DynamicAnimation.OnAnimationUpdateListener springUpdateListener = (animation, value, velocity) -> {
            updateStrapPosition();
        };
        springX.addUpdateListener(springUpdateListener);
        springY.addUpdateListener(springUpdateListener);


        // 4. Touch Listener (Drag Logic)
        draggableCardContainer.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        springX.cancel();
                        springY.cancel();
                        dX = view.getTranslationX() - event.getRawX();
                        dY = view.getTranslationY() - event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        view.setTranslationX(event.getRawX() + dX);
                        view.setTranslationY(event.getRawY() + dY);

                        // PENTING: Update gambar tali saat sedang ditarik (Drag)
                        updateStrapPosition();
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        springX.start();
                        springY.start();
                        return true;
                }
                return false;
            }
        });
    }

    // --- FUNGSI BARU YANG KRUSIAL ---
    // Fungsi ini menghitung di mana posisi TENGAH ATAS dari container saat ini,
    // lalu menyuruh LanyardView untuk menggambar garis ke titik tersebut.
    private void updateStrapPosition() {
        if (draggableCardContainer != null && lanyardCanvasView != null) {
            // 1. Hitung posisi X tengah dari container
            // GetX() adalah posisi kiri container. Ditambah setengah lebarnya agar dapat titik tengah.
            float containerCenterX = draggableCardContainer.getX() + (draggableCardContainer.getWidth() / 2f);

            // 2. Hitung posisi Y atas dari container
            // GetY() adalah posisi atas container. Kita tambah sedikit offset (misal 10 pixel)
            // agar garis talinya terlihat masuk sedikit ke dalam clip.
            float containerTopY = draggableCardContainer.getY() + 10f;

            // 3. Kirim koordinat ini ke Custom View untuk digambar ulang
            lanyardCanvasView.updateEndPoint(containerCenterX, containerTopY);
        }
    }
}