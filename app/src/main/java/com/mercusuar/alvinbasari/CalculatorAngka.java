package com.mercusuar.alvinbasari;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
// import android.widget.Button; // <-- INI DIHAPUS, GANTI DENGAN BAWAH INI
import com.google.android.material.button.MaterialButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class CalculatorAngka extends AppCompatActivity {

    EditText angkaSatu, angkaDua;
    // Ubah tipe data dari Button ke MaterialButton agar bisa setStrokeColor
    MaterialButton btnTambah, btnKurang, btnKali, btnBagi;
    TextView hasil;

    char operasiAktif = ' ';

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator_angka);

        // Inisialisasi ID
        angkaSatu = findViewById(R.id.txtAngka1);
        angkaDua = findViewById(R.id.txtAngka2);
        btnTambah = findViewById(R.id.btnTambah);
        btnKurang = findViewById(R.id.btnKurang);
        btnKali = findViewById(R.id.btnKali);
        btnBagi = findViewById(R.id.btnBagi);
        hasil = findViewById(R.id.txtHasil);

        // Set Default Warna Tombol (Semua abu-abu dulu)
        aturWarnaTombol(null);

        // ==========================================
        // 1. EVENT LISTENER TOMBOL
        // ==========================================
        btnTambah.setOnClickListener(v -> {
            operasiAktif = '+';
            aturWarnaTombol(btnTambah);
            hitungOtomatis();
        });

        btnKurang.setOnClickListener(v -> {
            operasiAktif = '-';
            aturWarnaTombol(btnKurang);
            hitungOtomatis();
        });

        btnKali.setOnClickListener(v -> {
            operasiAktif = '*';
            aturWarnaTombol(btnKali);
            hitungOtomatis();
        });

        btnBagi.setOnClickListener(v -> {
            operasiAktif = '/';
            aturWarnaTombol(btnBagi);
            hitungOtomatis();
        });

        // ==========================================
        // 2. TEXT WATCHER (HITUNG SAAT KETIK)
        // ==========================================
        TextWatcher pemantau = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hitungOtomatis(); // Hitung setiap user mengetik
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        angkaSatu.addTextChangedListener(pemantau);
        angkaDua.addTextChangedListener(pemantau);
    }

    // ==========================================
    // LOGIKA HITUNG OTOMATIS
    // ==========================================
    private void hitungOtomatis() {
        if (operasiAktif == ' ') {
            return;
        }

        String str1 = angkaSatu.getText().toString();
        String str2 = angkaDua.getText().toString();

        if (str1.isEmpty() || str2.isEmpty()) {
            hasil.setText("0");
            return;
        }

        try {
            double a1 = Double.parseDouble(str1);
            double a2 = Double.parseDouble(str2);
            double hs = 0;

            switch (operasiAktif) {
                case '+': hs = a1 + a2; break;
                case '-': hs = a1 - a2; break;
                case '*': hs = a1 * a2; break;
                case '/':
                    if (a2 == 0) {
                        hasil.setText("Error");
                        return;
                    }
                    hs = a1 / a2;
                    break;
            }

            if (hs == (long) hs) {
                hasil.setText(String.format("%d", (long) hs));
            } else {
                hasil.setText(String.valueOf(hs));
            }

        } catch (NumberFormatException e) {
            hasil.setText("0");
        }
    }

    // ==========================================
    // LOGIKA TAMPILAN (WARNA)
    // ==========================================
    // Perhatikan parameternya sekarang MaterialButton
    private void aturWarnaTombol(MaterialButton tombolAktif) {
        MaterialButton[] semuaTombol = {btnTambah, btnKurang, btnKali, btnBagi};

        // Ganti R.color.colorPrimary dengan warna tema Anda jika ungu tidak muncul
        // Jika error "Cannot resolve color", pastikan colors.xml ada isinya atau pakai Color.parseColor("#6200EE")
        int warnaAktif = ContextCompat.getColor(this, R.color.colorPrimary);
        int warnaPasifBg = Color.WHITE;
        int warnaPasifTeks = Color.DKGRAY;
        int warnaBorderPasif = Color.parseColor("#CCCCCC"); // Abu muda untuk border pasif

        for (MaterialButton btn : semuaTombol) {
            if (btn == tombolAktif) {
                // -- STATE AKTIF --
                // Background jadi warna primary
                btn.setBackgroundTintList(ColorStateList.valueOf(warnaAktif));
                // Teks jadi putih
                btn.setTextColor(Color.WHITE);
                // Border/Stroke menyesuaikan warna background
                btn.setStrokeColor(ColorStateList.valueOf(warnaAktif));
            } else {
                // -- STATE PASIF --
                // Background putih
                btn.setBackgroundTintList(ColorStateList.valueOf(warnaPasifBg));
                // Teks abu-abu tua
                btn.setTextColor(warnaPasifTeks);
                // Border/Stroke abu-abu muda (bukan ungu)
                btn.setStrokeColor(ColorStateList.valueOf(warnaBorderPasif));
            }
        }
    }
}