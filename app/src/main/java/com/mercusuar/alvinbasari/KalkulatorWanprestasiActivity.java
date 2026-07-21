package com.mercusuar.alvinbasari;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Locale;

// Ini adalah Activity yang saya buat untuk menangani semua logika terkait layar Kalkulator Wanprestasi.
public class KalkulatorWanprestasiActivity extends AppCompatActivity {

    // --- DEKLARASI VARIABEL UNTUK KOMPONEN UI ---
    // Saya deklarasikan semua komponen UI di sini agar bisa diakses dari berbagai metode di dalam kelas ini.
    private EditText editPokokUtang, editTanggalPerhitungan;
    private CheckBox checkAdaKetentuanDenda;
    private LinearLayout layoutDendaKontraktual, layoutBungaMoratoir;
    private EditText editPersentaseDenda, editTanggalJatuhTempo;
    private RadioGroup radioGroupPeriodeDenda;
    private EditText editTanggalGugatanDiajukan;
    private Button btnHitungDenda;

    // Saya buat formatter ini sekali saja sebagai konstanta agar efisien.
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Metode onCreate ini adalah titik masuk utama saat layar ini dibuat.
     * Di sini saya mengatur layout dan memanggil metode-metode inisialisasi lainnya.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Menghubungkan layout XML ke activity ini.
        setContentView(R.layout.activity_kalkulator_wanprestasi);

        // Memanggil metode-metode helper yang sudah saya siapkan.
        setupViews();       // Untuk menghubungkan variabel dengan komponen UI.
        setupListeners();   // Untuk mengatur semua aksi pengguna.
        updateVisibility(); // Untuk mengatur tampilan awal UI.
    }

    /**
     * Metode ini saya gunakan untuk menginisialisasi semua variabel komponen UI
     * dengan mencarinya di layout menggunakan ID masing-masing.
     */
    private void setupViews() {
        editPokokUtang = findViewById(R.id.editPokokUtang);

        // --- KODE PENTING: FORMAT PEMISAH RIBUAN OTOMATIS ---
        // Saya tambahkan TextWatcher untuk memformat input pengguna secara real-time.
        editPokokUtang.addTextChangedListener(new TextWatcher() {
            private String current = "";
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Saya cek `!s.toString().equals(current)` untuk mencegah loop tak terbatas.
                if (!s.toString().equals(current)) {
                    // Hapus listener sementara agar tidak memicu dirinya sendiri saat saya set text baru.
                    editPokokUtang.removeTextChangedListener(this);

                    // Saya bersihkan string dari semua format sebelumnya (koma atau titik).
                    String cleanString = s.toString().replaceAll("[,.]", "");

                    if (!cleanString.isEmpty()) {
                        try {
                            // Ubah string bersih menjadi angka, format dengan pemisah ribuan, lalu set kembali ke EditText.
                            double parsed = Double.parseDouble(cleanString);
                            String formatted = new DecimalFormat("#,###").format(parsed);
                            current = formatted;
                            editPokokUtang.setText(formatted);
                            editPokokUtang.setSelection(formatted.length()); // Pindahkan kursor ke akhir.
                        } catch (NumberFormatException e) {
                            // Abaikan jika ada error, misalnya saat pengguna mengetik karakter non-numerik.
                        }
                    } else {
                        current = "";
                        editPokokUtang.setText("");
                    }

                    // Tambahkan kembali listener setelah selesai.
                    editPokokUtang.addTextChangedListener(this);
                }
            }
        });

        // Inisialisasi sisa komponen UI lainnya.
        editTanggalPerhitungan = findViewById(R.id.editTanggalPerhitungan);
        checkAdaKetentuanDenda = findViewById(R.id.checkAdaKetentuanDenda);
        layoutDendaKontraktual = findViewById(R.id.layoutDendaKontraktual);
        layoutBungaMoratoir = findViewById(R.id.layoutBungaMoratoir);
        editPersentaseDenda = findViewById(R.id.editPersentaseDenda);
        editTanggalJatuhTempo = findViewById(R.id.editTanggalJatuhTempo);
        radioGroupPeriodeDenda = findViewById(R.id.radioGroupPeriodeDenda);
        editTanggalGugatanDiajukan = findViewById(R.id.editTanggalGugatanDiajukan);
        btnHitungDenda = findViewById(R.id.btnHitungDenda);

        // Saya set tanggal hari ini sebagai default agar memudahkan pengguna.
        editTanggalPerhitungan.setText(LocalDate.now().format(dateFormatter));
    }

    /**
     * Di sini saya mendaftarkan semua listener untuk interaksi pengguna.
     */
    private void setupListeners() {
        // Listener untuk checkbox, akan memanggil updateVisibility saat statusnya berubah.
        checkAdaKetentuanDenda.setOnCheckedChangeListener((buttonView, isChecked) -> updateVisibility());
        // Listener untuk tombol hitung, akan memanggil metode inti `hitungDenda`.
        btnHitungDenda.setOnClickListener(v -> hitungDenda());

        // Listener untuk input tanggal, akan menampilkan dialog kalender saat diklik.
        editTanggalPerhitungan.setOnClickListener(v -> showDatePickerDialog(editTanggalPerhitungan));
        editTanggalJatuhTempo.setOnClickListener(v -> showDatePickerDialog(editTanggalJatuhTempo));
        editTanggalGugatanDiajukan.setOnClickListener(v -> showDatePickerDialog(editTanggalGugatanDiajukan));
    }

    /**
     * Metode helper untuk membuat UI lebih dinamis.
     * Menampilkan/menyembunyikan bagian form denda kontraktual atau bunga moratoir
     * berdasarkan status checkbox.
     */
    private void updateVisibility() {
        if (checkAdaKetentuanDenda.isChecked()) {
            layoutDendaKontraktual.setVisibility(View.VISIBLE);
            layoutBungaMoratoir.setVisibility(View.GONE);
        } else {
            layoutDendaKontraktual.setVisibility(View.GONE);
            layoutBungaMoratoir.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Metode helper untuk menampilkan dialog pemilih tanggal (kalender).
     * Ini reusable untuk semua input tanggal yang saya punya.
     */
    private void showDatePickerDialog(final EditText editText) {
        Calendar calendar = Calendar.getInstance();
        // ... (logika untuk menampilkan kalender)
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            LocalDate selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
            editText.setText(selectedDate.format(dateFormatter));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    /**
     * Ini adalah "otak" dari kalkulator, di mana semua proses perhitungan dipicu.
     */
    private void hitungDenda() {
        // --- LANGKAH 1: VALIDASI DAN PARSING INPUT ---
        BigDecimal pokokUtang;
        LocalDate tanggalPerhitungan;

        try {
            // KODE PENTING: Membersihkan string dari format ribuan sebelum diubah menjadi angka.
            // Contoh: "100.000.000" menjadi "100000000".
            String cleanString = editPokokUtang.getText().toString().replaceAll("[,.]", "");
            pokokUtang = new BigDecimal(cleanString);
            if (pokokUtang.compareTo(BigDecimal.ZERO) <= 0) {
                Toast.makeText(this, "Pokok Utang harus lebih besar dari nol", Toast.LENGTH_SHORT).show();
                return; // Hentikan eksekusi jika tidak valid.
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Pokok Utang tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            tanggalPerhitungan = LocalDate.parse(editTanggalPerhitungan.getText().toString(), dateFormatter);
        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Tanggal Perhitungan tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        HasilPerhitungan hasil = null;

        // --- LANGKAH 2: MENENTUKAN JALUR PERHITUNGAN ---
        // Saya cek apakah pengguna memilih perhitungan denda berdasarkan kontrak atau tidak.
        if (checkAdaKetentuanDenda.isChecked()) {
            // SKENARIO 1: Menghitung denda kontraktual.
            // Saya ambil semua input yang relevan untuk skenario ini.
            double persentaseDenda;
            LocalDate tanggalJatuhTempo;
            PeriodeDenda periodeDenda;

            try {
                persentaseDenda = Double.parseDouble(editPersentaseDenda.getText().toString());
                if (persentaseDenda <= 0) {
                    Toast.makeText(this, "Persentase Denda harus lebih besar dari nol", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Persentase Denda tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                tanggalJatuhTempo = LocalDate.parse(editTanggalJatuhTempo.getText().toString(), dateFormatter);
            } catch (DateTimeParseException e) {
                Toast.makeText(this, "Tanggal Jatuh Tempo tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = radioGroupPeriodeDenda.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Pilih periode denda", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedId == R.id.radioHarian) {
                periodeDenda = PeriodeDenda.HARIAN;
            } else if (selectedId == R.id.radioMingguan) {
                periodeDenda = PeriodeDenda.MINGGUAN;
            } else if (selectedId == R.id.radioBulanan) {
                periodeDenda = PeriodeDenda.BULANAN;
            } else { // R.id.radioTahunan
                periodeDenda = PeriodeDenda.TAHUNAN;
            }

            // Saya delegasikan logika perhitungan ke kelas lain agar Activity ini tidak terlalu gemuk.
            hasil = KalkulatorWanprestasi.hitungDendaKontraktual(
                    pokokUtang, persentaseDenda, periodeDenda, tanggalJatuhTempo, tanggalPerhitungan
            );

        } else {
            // SKENARIO 2: Menghitung bunga moratoir (bunga hukum).
            LocalDate tanggalGugatanDiajukan;

            try {
                tanggalGugatanDiajukan = LocalDate.parse(editTanggalGugatanDiajukan.getText().toString(), dateFormatter);
            } catch (DateTimeParseException e) {
                Toast.makeText(this, "Tanggal Gugatan Diajukan tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            // Panggil metode perhitungan yang sesuai.
            hasil = KalkulatorWanprestasi.hitungBungaMoratoir(
                    pokokUtang, tanggalGugatanDiajukan, tanggalPerhitungan
            );
        }

        // --- LANGKAH 3: MENAMPILKAN HASIL ---
        // Jika perhitungan berhasil (hasil tidak null), tampilkan hasilnya ke UI dengan layout baru.
        if (hasil != null) {
            displayResult(hasil);
        }
    }
    
    /**
     * Method untuk menampilkan hasil dengan layout card yang terstruktur.
     */
    private void displayResult(HasilPerhitungan hasil) {
        // Format currency
        java.util.Locale localeID = new java.util.Locale("in", "ID");
        java.text.NumberFormat currencyFormat = java.text.NumberFormat.getCurrencyInstance(localeID);
        
        // Show all cards
        findViewById(R.id.cardTotal).setVisibility(View.VISIBLE);
        findViewById(R.id.cardDetail).setVisibility(View.VISIBLE);
        findViewById(R.id.cardPenjelasan).setVisibility(View.VISIBLE);
        findViewById(R.id.cardDasarHukum).setVisibility(View.VISIBLE);
        findViewById(R.id.cardRekomendasi).setVisibility(View.VISIBLE);
        findViewById(R.id.cardDisclaimer).setVisibility(View.VISIBLE);
        
        // Populate total
        TextView textTotal = findViewById(R.id.textTotalDenda);
        textTotal.setText(currencyFormat.format(hasil.getTotalDenda()));
        
        // Populate detail
        TextView textDetail = findViewById(R.id.textDetailPerhitungan);
        textDetail.setText(hasil.getDetailPerhitungan());
        
        // Populate penjelasan
        TextView textPenjelasan = findViewById(R.id.textPenjelasanHukum);
        textPenjelasan.setText(hasil.getPenjelasanHukum());
        
        // Populate dasar hukum
        TextView textDasarHukum = findViewById(R.id.textDasarHukum);
        StringBuilder dasarHukumText = new StringBuilder();
        for (String dasar : hasil.getDasarHukum()) {
            dasarHukumText.append("• ").append(dasar).append("\n\n");
        }
        textDasarHukum.setText(dasarHukumText.toString().trim());
        
        // Populate rekomendasi
        TextView textRekomendasi = findViewById(R.id.textRekomendasi);
        StringBuilder rekomendasiText = new StringBuilder();
        for (String rekomendasi : hasil.getRekomendasiTindakan()) {
            rekomendasiText.append("✓ ").append(rekomendasi).append("\n\n");
        }
        textRekomendasi.setText(rekomendasiText.toString().trim());
    }
}

