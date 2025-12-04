package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeParseException;

// Ini adalah Activity yang saya buat untuk menangani semua logika terkait layar Kalkulator Ganti Rugi PMH.
public class KalkulatorGantiRugiPMHActivity extends AppCompatActivity {

    // --- DEKLARASI VARIABEL UNTUK KOMPONEN UI ---
    private EditText editKerugianMateriil, editKerugianImmateriil;
    private RadioGroup radioGroupTingkatKesalahan, radioGroupFaktorPenyebab;
    private CheckBox checkAdaMediasi;
    private Button btnHitungGantiRugi;
    private TextView textResultPMH;

    /**
     * Metode onCreate, titik masuk utama saat layar ini dibuat.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kalkulator_ganti_rugi_pmh);

        // Memanggil metode-metode helper yang sudah saya siapkan.
        setupViews();
        setupListeners();
    }

    /**
     * KODE PENTING: Metode helper untuk membuat TextWatcher pemisah ribuan.
     * Saya buat metode ini agar bisa digunakan kembali untuk beberapa EditText,
     * ini menghindari duplikasi kode (prinsip DRY - Don't Repeat Yourself).
     * @param editText EditText yang akan diberi listener.
     * @return sebuah instance TextWatcher yang sudah dikonfigurasi.
     */
    private TextWatcher createThousandSeparatorTextWatcher(final EditText editText) {
        return new TextWatcher() {
            private String current = "";
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    editText.removeTextChangedListener(this);

                    String cleanString = s.toString().replaceAll("[,.]", "");

                    if (!cleanString.isEmpty()) {
                        try {
                            double parsed = Double.parseDouble(cleanString);
                            String formatted = new DecimalFormat("#,###").format(parsed);
                            current = formatted;
                            editText.setText(formatted);
                            editText.setSelection(formatted.length());
                        } catch (NumberFormatException e) {
                            // Abaikan jika ada error.
                        }
                    } else {
                        current = "";
                        editText.setText("");
                    }

                    editText.addTextChangedListener(this);
                }
            }
        };
    }

    /**
     * Metode ini saya gunakan untuk menginisialisasi semua variabel komponen UI.
     */
    private void setupViews() {
        editKerugianMateriil = findViewById(R.id.editKerugianMateriil);
        editKerugianImmateriil = findViewById(R.id.editKerugianImmateriil);

        // Menggunakan metode helper yang sudah saya buat untuk menerapkan format ribuan
        // ke kedua input field nominal.
        editKerugianMateriil.addTextChangedListener(createThousandSeparatorTextWatcher(editKerugianMateriil));
        editKerugianImmateriil.addTextChangedListener(createThousandSeparatorTextWatcher(editKerugianImmateriil));

        // Inisialisasi sisa komponen UI lainnya.
        radioGroupTingkatKesalahan = findViewById(R.id.radioGroupTingkatKesalahan);
        radioGroupFaktorPenyebab = findViewById(R.id.radioGroupFaktorPenyebab);
        checkAdaMediasi = findViewById(R.id.checkAdaMediasi);
        btnHitungGantiRugi = findViewById(R.id.btnHitungGantiRugi);
        textResultPMH = findViewById(R.id.textResultPMH);
    }

    /**
     * Di sini saya mendaftarkan listener untuk tombol hitung.
     */
    private void setupListeners() {
        btnHitungGantiRugi.setOnClickListener(v -> hitungGantiRugi());
    }

    /**
     * Ini adalah "otak" dari kalkulator PMH, di mana semua proses perhitungan dipicu.
     */
    private void hitungGantiRugi() {
        // --- LANGKAH 1: VALIDASI DAN PARSING INPUT ---
        BigDecimal kerugianMateriil;
        BigDecimal kerugianImmateriil;

        try {
            // KODE PENTING: Membersihkan string dari format ribuan sebelum diubah menjadi angka.
            String cleanMateriil = editKerugianMateriil.getText().toString().replaceAll("[,.]", "");
            // Jika inputnya kosong setelah dibersihkan, saya anggap nilainya "0".
            kerugianMateriil = new BigDecimal(cleanMateriil.isEmpty() ? "0" : cleanMateriil);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Kerugian Materiil tidak valid", Toast.LENGTH_SHORT).show();
            return; // Hentikan eksekusi jika tidak valid.
        }

        try {
            // Lakukan hal yang sama untuk kerugian immateriil.
            String cleanImmateriil = editKerugianImmateriil.getText().toString().replaceAll("[,.]", "");
            kerugianImmateriil = new BigDecimal(cleanImmateriil.isEmpty() ? "0" : cleanImmateriil);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Kerugian Immateriil tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- LANGKAH 2: MENGAMBIL INPUT PILIHAN ---
        // Mengambil nilai dari RadioGroup untuk tingkat kesalahan.
        TingkatKesalahan tingkatKesalahan;
        int selectedKesalahanId = radioGroupTingkatKesalahan.getCheckedRadioButtonId();
        if (selectedKesalahanId == -1) {
            Toast.makeText(this, "Pilih tingkat kesalahan", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedKesalahanId == R.id.radioRingan) {
            tingkatKesalahan = TingkatKesalahan.RINGAN;
        } else if (selectedKesalahanId == R.id.radioBerat) {
            tingkatKesalahan = TingkatKesalahan.BERAT;
        } else { // R.id.radioKesengajaan
            tingkatKesalahan = TingkatKesalahan.KESENGAJAAN;
        }

        // Mengambil nilai dari RadioGroup untuk faktor penyebab.
        FaktorPenyebab faktorPenyebab;
        int selectedPenyebabId = radioGroupFaktorPenyebab.getCheckedRadioButtonId();
        // ... (logika serupa untuk faktor penyebab)
        if (selectedPenyebabId == R.id.radioLangsung) {
            faktorPenyebab = FaktorPenyebab.LANGSUNG;
        } else { // R.id.radioTidakLangsung
            faktorPenyebab = FaktorPenyebab.TIDAK_LANGSUNG;
        }

        // Mengambil status checkbox mediasi.
        boolean adaMediasi = checkAdaMediasi.isChecked();

        // --- LANGKAH 3: DELEGASI PERHITUNGAN ---
        // Saya panggil metode statis dari kelas lain untuk melakukan perhitungan.
        // Ini menjaga Activity saya tetap bersih dan fokus pada tugas UI.
        HasilGantiRugi hasil = KalkulatorGantiRugiPMH.hitungGantiRugi(
                kerugianMateriil, kerugianImmateriil, tingkatKesalahan, faktorPenyebab, adaMediasi
        );

        // --- LANGKAH 4: MENAMPILKAN HASIL ---
        // Jika perhitungan berhasil, tampilkan hasilnya ke UI.
        if (hasil != null) {
            textResultPMH.setText(hasil.toFormattedString());
        }
    }
}

