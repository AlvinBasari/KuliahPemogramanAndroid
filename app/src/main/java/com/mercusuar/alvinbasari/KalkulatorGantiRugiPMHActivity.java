package com.mercusuar.alvinbasari;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class KalkulatorGantiRugiPMHActivity extends AppCompatActivity {

    // Input Fields
    private AutoCompleteTextView spinnerKategoriKasus;
    private TextInputEditText editKerugianNyata, editBiayaDikeluarkan, editKehilanganPendapatan, editKeuntunganHilang;
    private TextInputEditText editTanggalKejadian;
    private RadioGroup radioGroupPenderitaan;
    private RadioGroup radioGroupTingkatKesalahan;
    private Slider sliderKontribusiKorban;
    private TextView textKontribusiValue;
    private RadioGroup radioGroupFaktorPenyebab;
    private CheckBox checkAdaMediasi;
    private Button btnHitungGantiRugi;

    // Data
    private LocalDate tanggalKejadianVal = LocalDate.now();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kalkulator_ganti_rugi_pmh);

        setupViews();
        setupListeners();
        setupSpinner();
    }

    private void setupViews() {
        spinnerKategoriKasus = findViewById(R.id.spinnerKategoriKasus);
        
        editKerugianNyata = findViewById(R.id.editKerugianNyata);
        editBiayaDikeluarkan = findViewById(R.id.editBiayaDikeluarkan);
        editKehilanganPendapatan = findViewById(R.id.editKehilanganPendapatan);
        editKeuntunganHilang = findViewById(R.id.editKeuntunganHilang);
        
        editTanggalKejadian = findViewById(R.id.editTanggalKejadian);
        editTanggalKejadian.setText(tanggalKejadianVal.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        radioGroupPenderitaan = findViewById(R.id.radioGroupPenderitaan);
        radioGroupTingkatKesalahan = findViewById(R.id.radioGroupTingkatKesalahan);
        
        sliderKontribusiKorban = findViewById(R.id.sliderKontribusiKorban);
        textKontribusiValue = findViewById(R.id.textKontribusiValue);
        
        radioGroupFaktorPenyebab = findViewById(R.id.radioGroupFaktorPenyebab);
        checkAdaMediasi = findViewById(R.id.checkAdaMediasi);
        
        btnHitungGantiRugi = findViewById(R.id.btnHitungGantiRugi);

        // Formatters
        editKerugianNyata.addTextChangedListener(createThousandSeparatorTextWatcher(editKerugianNyata));
        editBiayaDikeluarkan.addTextChangedListener(createThousandSeparatorTextWatcher(editBiayaDikeluarkan));
        editKehilanganPendapatan.addTextChangedListener(createThousandSeparatorTextWatcher(editKehilanganPendapatan));
        editKeuntunganHilang.addTextChangedListener(createThousandSeparatorTextWatcher(editKeuntunganHilang));
    }

    private void setupSpinner() {
        List<String> categories = new ArrayList<>();
        for (KategoriKasus k : KategoriKasus.values()) {
            categories.add(k.name().replace("_", " "));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerKategoriKasus.setAdapter(adapter);
    }

    private void setupListeners() {
        btnHitungGantiRugi.setOnClickListener(v -> hitung());

        editTanggalKejadian.setOnClickListener(v -> showDatePicker());

        sliderKontribusiKorban.addOnChangeListener((slider, value, fromUser) -> {
            textKontribusiValue.setText((int)value + "%");
        });
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            tanggalKejadianVal = LocalDate.of(year, month + 1, dayOfMonth);
            editTanggalKejadian.setText(tanggalKejadianVal.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }, tanggalKejadianVal.getYear(), tanggalKejadianVal.getMonthValue() - 1, tanggalKejadianVal.getDayOfMonth());
        dialog.show();
    }

    private void hitung() {
        // 1. Get Kategori
        String catStr = spinnerKategoriKasus.getText().toString();
        if (catStr.isEmpty()) {
            spinnerKategoriKasus.setError("Pilih Kategori Kasus");
            return;
        }
        KategoriKasus kategori = KategoriKasus.valueOf(catStr.replace(" ", "_"));

        // 2. Get Materiil Inputs
        BigDecimal nyata = parseCurrency(editKerugianNyata);
        BigDecimal keluar = parseCurrency(editBiayaDikeluarkan);
        BigDecimal income = parseCurrency(editKehilanganPendapatan);
        BigDecimal profit = parseCurrency(editKeuntunganHilang);
        
        RincianMateriil materiil = new RincianMateriil(nyata, keluar, income, profit);

        // 3. Get Enum Selections
        TingkatPenderitaan penderitaan = getSelectedPenderitaan();
        TingkatKesalahan kesalahan = getSelectedKesalahan();
        FaktorPenyebab penyebab = getSelectedPenyebab();
        
        // 4. Other inputs
        double kontribusiKorban = sliderKontribusiKorban.getValue();
        boolean mediasi = checkAdaMediasi.isChecked();

        // CALCULATION CALL
        HasilGantiRugi hasil = KalkulatorGantiRugiPMH.hitungKomprehensif(
                kategori, 
                materiil, 
                penderitaan, 
                kesalahan, 
                kontribusiKorban, 
                penyebab, 
                tanggalKejadianVal, 
                mediasi
        );

        displayResult(hasil);
    }

    private void displayResult(HasilGantiRugi hasil) {
        findViewById(R.id.cardTotal).setVisibility(View.VISIBLE);
        findViewById(R.id.cardDetail).setVisibility(View.VISIBLE);
        findViewById(R.id.cardRekomendasi).setVisibility(View.VISIBLE);
        findViewById(R.id.cardDisclaimer).setVisibility(View.VISIBLE);

        TextView textTotal = findViewById(R.id.textTotalGantiRugi);
        textTotal.setText(KalkulatorGantiRugiPMH.formatCurrency(hasil.getTotalAkhir()));

        // --- NEW: Populate Dynamic Rows ---
        android.widget.LinearLayout container = findViewById(R.id.layoutResultContainer);
        container.removeAllViews();

        for (DetailItem item : hasil.getDetailItems()) {
            View row = getLayoutInflater().inflate(R.layout.item_result_row, container, false);
            TextView textLabel = row.findViewById(R.id.textLabel);
            TextView textValue = row.findViewById(R.id.textValue);

            textLabel.setText(item.label);
            textValue.setText(item.value);

            // Styling Logic
            if (item.isHeader) {
                textLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                textLabel.setTextColor(getResources().getColor(R.color.colorPrimary));
                textValue.setVisibility(View.GONE); // Headers usually don't have value on same line, or handle if they do
                row.setPadding(0, 16, 0, 8); // Add spacing before section
            }
            
            if (item.isDeduction) {
                textValue.setTextColor(android.graphics.Color.RED);
            }
            
            if (item.isHighlight) {
                // Subtotals
                textLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                textValue.setTypeface(null, android.graphics.Typeface.BOLD);
                row.setPadding(0, 8, 0, 8);
                // Maybe add a top border/divider programmatically or rely on XML divider
            }

            container.addView(row);
        }

        // Populate Rekomendasi
        TextView textRekomendasi = findViewById(R.id.textRekomendasi);
        StringBuilder sb = new StringBuilder();
        for (String rek : hasil.getRekomendasiTindakan()) {
            sb.append("✓ ").append(rek).append("\n\n");
        }
        textRekomendasi.setText(sb.toString().trim());
    }

    // --- Helpers ---

    private BigDecimal parseCurrency(EditText et) {
        String clean = et.getText().toString().replaceAll("[,.]", "");
        if (clean.isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(clean);
    }
    
    private TingkatPenderitaan getSelectedPenderitaan() {
        int id = radioGroupPenderitaan.getCheckedRadioButtonId();
        if (id == R.id.radioPenderitaanRingan) return TingkatPenderitaan.RINGAN;
        if (id == R.id.radioPenderitaanSedang) return TingkatPenderitaan.SEDANG;
        if (id == R.id.radioPenderitaanBerat) return TingkatPenderitaan.BERAT;
        return TingkatPenderitaan.SANGAT_BERAT;
    }
    
    // Note: Assuming these IDs match the XML. I reused names properly.
    private TingkatKesalahan getSelectedKesalahan() {
        int id = radioGroupTingkatKesalahan.getCheckedRadioButtonId();
        if (id == R.id.radioPelakuRingan) return TingkatKesalahan.RINGAN;
        if (id == R.id.radioPelakuSengaja) return TingkatKesalahan.KESENGAJAAN;
        return TingkatKesalahan.BERAT;
    }

    private FaktorPenyebab getSelectedPenyebab() {
       int id = radioGroupFaktorPenyebab.getCheckedRadioButtonId();
       if (id == R.id.radioTidakLangsung) return FaktorPenyebab.TIDAK_LANGSUNG;
       return FaktorPenyebab.LANGSUNG;
    }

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
                        } catch (NumberFormatException e) {}
                    } else {
                        current = "";
                        editText.setText("");
                    }
                    editText.addTextChangedListener(this);
                }
            }
        };
    }
}
