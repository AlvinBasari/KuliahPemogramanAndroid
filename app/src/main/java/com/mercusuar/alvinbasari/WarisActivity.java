package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class WarisActivity extends AppCompatActivity {

    // Input components
    private EditText editTotalHarta, editAnakLaki, editAnakPerempuan, editCucuLaki, editCucuPerempuan;
    private EditText editSaudaraLkKandung, editSaudaraPrKandung, editSaudaraLkSeayah, editSaudaraPrSeayah, editSaudaraLkSeibu, editSaudaraPrSeibu, editPaman, editSepupu;
    private CheckBox checkSuami, checkAyah, checkIbu, checkKakek, checkNenek;
    private Spinner spinnerIstri;
    private MaterialButton btnHitungWaris;

    // Result card components
    private MaterialCardView cardTotalHarta, cardKasusKhusus, cardSisaHarta, cardDisclaimer;
    private TextView textTotalHartaResult, textKasusKhusus, textSisaHarta, textSisaHartaLabel;
    private LinearLayout containerAhliWaris;

    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waris);

        setupViews();
        btnHitungWaris.setOnClickListener(v -> hitungWaris());
    }

    private void setupViews() {
        editTotalHarta = findViewById(R.id.editTotalHarta);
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
                    String cleanString = s.toString().replaceAll("[Rp,.\\s]", "");
                    if (!cleanString.isEmpty()) {
                        try {
                            double parsed = Double.parseDouble(cleanString);
                            String formatted = new DecimalFormat("#,###").format(parsed);
                            current = formatted;
                            editTotalHarta.setText(formatted);
                            editTotalHarta.setSelection(formatted.length());
                        } catch (NumberFormatException e) { }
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
        editCucuLaki = findViewById(R.id.editCucuLaki);
        editCucuPerempuan = findViewById(R.id.editCucuPerempuan);
        checkSuami = findViewById(R.id.checkSuami);
        checkAyah = findViewById(R.id.checkAyah);
        checkIbu = findViewById(R.id.checkIbu);
        checkKakek = findViewById(R.id.checkKakek);
        checkNenek = findViewById(R.id.checkNenek);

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

        // Result cards
        cardTotalHarta = findViewById(R.id.cardTotalHarta);
        cardKasusKhusus = findViewById(R.id.cardKasusKhusus);
        cardSisaHarta = findViewById(R.id.cardSisaHarta);
        cardDisclaimer = findViewById(R.id.cardDisclaimer);

        textTotalHartaResult = findViewById(R.id.textTotalHartaResult);
        textKasusKhusus = findViewById(R.id.textKasusKhusus);
        textSisaHarta = findViewById(R.id.textSisaHarta);
        textSisaHartaLabel = findViewById(R.id.textSisaHartaLabel);
        containerAhliWaris = findViewById(R.id.containerAhliWaris);
        
        setupDynamicVisibility();
    }
    
    // UI Components for dynamic visibility
    private View cardAnak, cardSaudara, cardKerabat, containerCucu;

    private void setupDynamicVisibility() {
        cardAnak = findViewById(R.id.cardAnak);
        cardSaudara = findViewById(R.id.cardSaudara);
        cardKerabat = findViewById(R.id.cardKerabat);
        containerCucu = findViewById(R.id.containerCucu);

        // Listener untuk Anak Laki-laki (Menghalangi Cucu, Saudara, Kerabat)
        editAnakLaki.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateVisibility(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Listener untuk Ayah (Menghalangi Saudara, Kerabat)
        checkAyah.setOnCheckedChangeListener((buttonView, isChecked) -> updateVisibility());
        
        // Listener untuk Kakek (Menghalangi Kerabat)
        checkKakek.setOnCheckedChangeListener((buttonView, isChecked) -> updateVisibility());
    }

    private void updateVisibility() {
        int anakLaki = getIntFromEditText(editAnakLaki);
        boolean adaAyah = checkAyah.isChecked();
        boolean adaKakek = checkKakek.isChecked();

        // Aturan 1: Anak Laki-laki menghalangi Cucu (L/P)
        if (anakLaki > 0) {
            containerCucu.setVisibility(View.GONE);
        } else {
            containerCucu.setVisibility(View.VISIBLE);
        }

        // Aturan 2: Anak Laki-laki ATAU Ayah menghalangi Semua Saudara
        // (Note: Kakek tidak mutlak menghalangi saudara di banyak pendapat/KHI, jadi kita biarkan visible jika hanya ada kakek)
        if (anakLaki > 0 || adaAyah) {
            cardSaudara.setVisibility(View.GONE);
        } else {
            cardSaudara.setVisibility(View.VISIBLE);
        }

        // Aturan 3: Anak Laki-laki ATAU Ayah ATAU Kakek menghalangi Paman & Sepupu
        if (anakLaki > 0 || adaAyah || adaKakek) {
            cardKerabat.setVisibility(View.GONE);
        } else {
            cardKerabat.setVisibility(View.VISIBLE);
        }
    }

    private int getIntFromEditText(EditText editText) {
        String text = editText.getText().toString();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private void hitungWaris() {
        String totalHartaStr = editTotalHarta.getText().toString().replaceAll("[Rp,.\\s]", "");
        if (totalHartaStr.isEmpty()) {
            Toast.makeText(this, "Total harta tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }
        double totalHarta = Double.parseDouble(totalHartaStr);

        boolean suami = checkSuami.isChecked();
        int jumlahIstri = (int) spinnerIstri.getSelectedItem();
        boolean ayah = checkAyah.isChecked();
        boolean ibu = checkIbu.isChecked();
        boolean kakek = checkKakek.isChecked();
        boolean nenek = checkNenek.isChecked();

        int anakLaki = getIntFromEditText(editAnakLaki);
        int anakPerempuan = getIntFromEditText(editAnakPerempuan);
        int cucuLaki = getIntFromEditText(editCucuLaki);
        int cucuPerempuan = getIntFromEditText(editCucuPerempuan);
        int saudaraLkKandung = getIntFromEditText(editSaudaraLkKandung);
        int saudaraPrKandung = getIntFromEditText(editSaudaraPrKandung);
        int saudaraLkSeayah = getIntFromEditText(editSaudaraLkSeayah);
        int saudaraPrSeayah = getIntFromEditText(editSaudaraPrSeayah);
        int saudaraLkSeibu = getIntFromEditText(editSaudaraLkSeibu);
        int saudaraPrSeibu = getIntFromEditText(editSaudaraPrSeibu);
        int paman = getIntFromEditText(editPaman);
        int sepupu = getIntFromEditText(editSepupu);

        HitungWaris kalkulator = new HitungWaris();
        HasilWaris hasil = kalkulator.hitungStructured(totalHarta, suami, jumlahIstri, ayah, ibu, kakek, nenek,
                anakLaki, anakPerempuan, cucuLaki, cucuPerempuan,
                saudaraLkKandung, saudaraPrKandung,
                saudaraLkSeayah, saudaraPrSeayah,
                saudaraLkSeibu, saudaraPrSeibu,
                paman, sepupu);

        displayResults(hasil);
    }

    private void displayResults(HasilWaris hasil) {
        // Show Total Harta Card
        cardTotalHarta.setVisibility(View.VISIBLE);
        textTotalHartaResult.setText(formatRupiah.format(hasil.getTotalHarta()));

        // Kasus Khusus Card
        if (hasil.getKasusKhusus() != null && !hasil.getKasusKhusus().isEmpty()) {
            cardKasusKhusus.setVisibility(View.VISIBLE);
            textKasusKhusus.setText(hasil.getKasusKhusus());
        } else {
            cardKasusKhusus.setVisibility(View.GONE);
        }

        // Clear and rebuild ahli waris cards
        containerAhliWaris.removeAllViews();
        
        int[] cardColors = {
            0xFFE3F2FD, // Light Blue
            0xFFF3E5F5, // Light Purple
            0xFFE8F5E9, // Light Green
            0xFFFFF3E0, // Light Orange
            0xFFE0F7FA, // Light Cyan
            0xFFFCE4EC  // Light Pink
        };
        
        int colorIndex = 0;
        for (HasilWaris.AhliWarisItem ahliWaris : hasil.getDaftarAhliWaris()) {
            addAhliWarisCard(ahliWaris, cardColors[colorIndex % cardColors.length]);
            colorIndex++;
        }

        // Sisa Harta Card
        cardSisaHarta.setVisibility(View.VISIBLE);
        if (hasil.isSisaKeBaitulMaal()) {
            textSisaHartaLabel.setText("🏛️ Sisa Harta");
            textSisaHarta.setText(formatRupiah.format(hasil.getSisaHarta()) + "\n→ Diserahkan ke Baitul Maal (KHI Pasal 191)");
        } else {
            textSisaHartaLabel.setText("✅ Sisa Harta");
            textSisaHarta.setText("Rp 0 (Habis Dibagi)");
        }

        // Show Disclaimer
        cardDisclaimer.setVisibility(View.VISIBLE);
    }

    private void addAhliWarisCard(HasilWaris.AhliWarisItem item, int backgroundColor) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(16));
        card.setCardElevation(dpToPx(2));
        card.setCardBackgroundColor(backgroundColor);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        // Header: Emoji + Name
        TextView header = new TextView(this);
        String headerText = item.getEmoji() + " " + item.getNama();
        if (item.getJumlah() > 1) {
            headerText += " (×" + item.getJumlah() + ")";
        }
        header.setText(headerText);
        header.setTextSize(16);
        header.setTextColor(0xFF333333);
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(header);

        // Porsi
        TextView porsi = new TextView(this);
        porsi.setText("📐 Porsi: " + item.getPorsi());
        porsi.setTextSize(14);
        porsi.setTextColor(0xFF666666);
        porsi.setPadding(0, dpToPx(4), 0, 0);
        content.addView(porsi);

        // Amount
        TextView amount = new TextView(this);
        if (item.getJumlah() == 1) {
            amount.setText("💵 " + formatRupiah.format(item.getTotalBagian()));
        } else {
            amount.setText("💵 Total: " + formatRupiah.format(item.getTotalBagian()) +
                          "\n👤 Masing-masing: " + formatRupiah.format(item.getBagianPerOrang()));
        }
        amount.setTextSize(14);
        amount.setTextColor(0xFF333333);
        amount.setPadding(0, dpToPx(4), 0, 0);
        content.addView(amount);

        card.addView(content);
        containerAhliWaris.addView(card);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
