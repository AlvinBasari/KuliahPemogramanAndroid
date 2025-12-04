package com.mercusuar.alvinbasari;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class LanyardView extends View {

    private Paint paint;
    private float startX, startY; // Titik jangkar tetap di atas
    private float endX, endY;     // Titik ujung yang menempel pada klip bergerak

    public LanyardView(Context context) {
        super(context);
        init(context);
    }

    public LanyardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public LanyardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        paint = new Paint();
        // --- PENGATURAN GAYA TALI ---
        // Gunakan warna yang sama dengan background tali Anda sebelumnya
        paint.setColor(ContextCompat.getColor(context, R.color.colorPrimary)); // GANTI WARNA INI JIKA PERLU
        paint.setStrokeWidth(50f); // Ketebalan tali (misal 20 pixel)
        paint.setAntiAlias(true); // Agar pinggiran garis halus
        paint.setStrokeCap(Paint.Cap.ROUND); // Ujung tali membulat

        // Inisialisasi posisi awal sementara
        startX = 0; startY = 0;
        endX = 0; endY = 0;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Saat ukuran layar diketahui, tentukan titik jangkar tetap.
        // Kita ingin jangkar di tengah-tengah horizontal layar, di bagian paling atas.
        startX = w / 2f;
        startY = 0f; // Menempel di paling atas view ini
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // INI INTI NYA: Gambar garis dari titik Start ke titik End
        if (endY > startY) { // Hanya gambar jika ujungnya ada di bawah jangkar
            canvas.drawLine(startX, startY, endX, endY, paint);
        }
    }

    // --- FUNGSI PUBLIK UNTUK DIPANGGIL DARI ACTIVITY ---
    // Fungsi ini dipanggil saat kartu bergerak untuk mengupdate posisi ujung tali
    public void updateEndPoint(float x, float y) {
        this.endX = x;
        this.endY = y;
        // invalidate() menyuruh sistem untuk menggambar ulang (memanggil onDraw lagi)
        invalidate();
    }
}