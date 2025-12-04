package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

// Ini adalah Activity utama yang saya buat untuk mengontrol tampilan dan interaksi pengguna
// pada kalkulator hukum waris. Semua input dan output diatur di sini.
public class WarisActivity extends AppCompatActivity {

    // Deklarasi semua komponen UI yang saya gunakan di layout activity_waris.xml
    private EditText editTotalHarta, editAnakLaki, editAnakPerempuan;
    private EditText editSaudaraLkKandung, editSaudaraPrKandung, editSaudaraLkSeayah, editSaudaraPrSeayah, editSaudaraLkSeibu, editSaudaraPrSeibu, editPaman, editSepupu;
    private CheckBox checkSuami, checkAyah, checkIbu, checkKakek;
    private Spinner spinnerIstri; // Saya pakai Spinner untuk memilih jumlah istri
    private Button btnHitungWaris;
    private TextView textResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waris);

        // Saya inisialisasi semua View dan mengatur listener yang diperlukan.
        setupViews();

        // Mengatur aksi ketika tombol "Hitung Waris" ditekan.
        btnHitungWaris.setOnClickListener(v -> hitungWaris());
    }

    // Metode ini saya gunakan untuk menginisialisasi semua komponen UI dari layout.
    private void setupViews() {
        editTotalHarta = findViewById(R.id.editTotalHarta);
        // Saya tambahkan TextWatcher untuk memformat input harta dengan pemisah ribuan.
        editTotalHarta.addTextChangedListener(new TextWatcher() {
            private String current = "";
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    editTotalHarta.removeTextChangedListener(this);

                    // Menghapus semua karakter non-angka dan non-koma/titik untuk parsing.
                    String cleanString = s.toString().replaceAll("[Rp,.\\s]", "");

                    if (!cleanString.isEmpty()) {
                        try {
                            // Parsing angka dan memformatnya dengan pemisah ribuan.
                            double parsed = Double.parseDouble(cleanString);
                            String formatted = new DecimalFormat("#,###").format(parsed);
                            current = formatted;
                            editTotalHarta.setText(formatted);
                            // Mengatur kursor di akhir teks yang sudah diformat.
                            editTotalHarta.setSelection(formatted.length());
                        } catch (NumberFormatException e) {
                            // Handle exception jika input tidak valid.
                        }
                    } else {
                        current = "";
                        editTotalHarta.setText("");
                    }

                    editTotalHarta.addTextChangedListener(this);
                }
            }
        });

        editAnakLaki = findViewById(R.id.editAnakLaki);
        editAnakPerempuan = findViewById(R.id.editAnakPerempuan);

        checkSuami = findViewById(R.id.checkSuami);
        checkAyah = findViewById(R.id.checkAyah);
        checkIbu = findViewById(R.id.checkIbu);
        checkKakek = findViewById(R.id.checkKakek);

        // Setup Spinner untuk jumlah istri
        spinnerIstri = findViewById(R.id.spinnerIstri);
        Integer[] jumlahIstriOptions = new Integer[]{0, 1, 2, 3, 4};
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, jumlahIstriOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIstri.setAdapter(adapter);


        editSaudaraLkKandung = findViewById(R.id.editSaudaraLkKandung);
        editSaudaraPrKandung = findViewById(R.id.editSaudaraPrKandung);
        editSaudaraLkSeayah = findViewById(R.id.editSaudaraLkSeayah);
        editSaudaraPrSeayah = findViewById(R.id.editSaudaraPrSeayah);
        editSaudaraLkSeibu = findViewById(R.id.editSaudaraLkSeibu);
        editSaudaraPrSeibu = findViewById(R.id.editSaudaraPrSeibu);
        editPaman = findViewById(R.id.editPaman);
        editSepupu = findViewById(R.id.editSepupu);

        btnHitungWaris = findViewById(R.id.btnHitungWaris);
        textResult = findViewById(R.id.textResult);
    }

    // Metode bantu untuk mendapatkan nilai integer dari EditText, mengembalikan 0 jika kosong.
    private int getIntFromEditText(EditText editText) {
        String text = editText.getText().toString();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    // Metode utama untuk melakukan perhitungan waris ketika tombol ditekan.
    private void hitungWaris() {
        // Mengambil total harta dari EditText dan membersihkannya dari format ribuan.
        String totalHartaStr = editTotalHarta.getText().toString().replaceAll("[Rp,.\\s]", "");
        if (totalHartaStr.isEmpty()) {
            Toast.makeText(this, "Total harta tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }
        double totalHarta = Double.parseDouble(totalHartaStr);

        // Mengambil status ahli waris dari CheckBox dan Spinner.
        boolean suami = checkSuami.isChecked();
        int jumlahIstri = (int) spinnerIstri.getSelectedItem();
        boolean ayah = checkAyah.isChecked();
        boolean ibu = checkIbu.isChecked();
        boolean kakek = checkKakek.isChecked();

        // Mengambil jumlah ahli waris dari EditText.
        int anakLaki = getIntFromEditText(editAnakLaki);
        int anakPerempuan = getIntFromEditText(editAnakPerempuan);
        int saudaraLkKandung = getIntFromEditText(editSaudaraLkKandung);
        int saudaraPrKandung = getIntFromEditText(editSaudaraPrKandung);
        int saudaraLkSeayah = getIntFromEditText(editSaudaraLkSeayah);
        int saudaraPrSeayah = getIntFromEditText(editSaudaraPrSeayah);
        int saudaraLkSeibu = getIntFromEditText(editSaudaraLkSeibu);
        int saudaraPrSeibu = getIntFromEditText(editSaudaraPrSeibu);
        int paman = getIntFromEditText(editPaman);
        int sepupu = getIntFromEditText(editSepupu);

        // Memanggil kelas HitungWaris untuk melakukan perhitungan.
        HitungWaris kalkulator = new HitungWaris();
        String hasil = kalkulator.hitung(totalHarta, suami, jumlahIstri, ayah, ibu, kakek,
                anakLaki, anakPerempuan,
                saudaraLkKandung, saudaraPrKandung,
                saudaraLkSeayah, saudaraPrSeayah,
                saudaraLkSeibu, saudaraPrSeibu,
                paman, sepupu);

        // Menampilkan hasil perhitungan ke TextView.
        textResult.setText(hasil);
    }
}
