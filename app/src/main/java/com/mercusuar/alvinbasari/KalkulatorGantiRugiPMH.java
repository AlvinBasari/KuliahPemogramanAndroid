package com.mercusuar.alvinbasari;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Istilah Hukum Penting:
 * - PMH (Perbuatan Melawan Hukum): Pasal 1365 KUHPerdata.
 * - Kerugian Materiil: Kerugian nyata yang diderita.
 * - Kerugian Immateriil: Kerugian moril/batin.
 * - Bunga Moratoir: Bunga karena kelalaian (6% per tahun).
 */

enum TingkatKesalahan {
    RINGAN, // Kelalaian ringan (culpa levis)
    BERAT, // Kelalaian berat (culpa lata)
    KESENGAJAAN // Dolus
}

enum FaktorPenyebab {
    LANGSUNG, // Direct causation
    TIDAK_LANGSUNG // Indirect causation
}

enum KategoriKasus {
    UMUM,
    PENCEMARAN_NAMA_BAIK,
    KECELAKAAN_LALU_LINTAS,
    KERUSAKAN_PROPERTI,
    CIDERA_JANJI_BISNIS, // Wanprestasi yang menjadi PMH
    MALPRAKTIK,
    PERBUATAN_CURANG
}

enum TingkatPenderitaan {
    RINGAN,
    SEDANG,
    BERAT,
    SANGAT_BERAT
}

/**
 * Data class untuk Rincian Kerugian Materiil
 */
class RincianMateriil {
    BigDecimal kerugianNyata; // Actual Loss (biaya perbaikan, pengobatan)
    BigDecimal biayaDikeluarkan; // Cost incurred (transport, sewa pengganti)
    BigDecimal kehilanganPendapatan; // Lost Income (gaji selama sakit)
    BigDecimal keuntunganHilang; // Lost Profit (keuntungan bisnis yang gagal didapat)

    public RincianMateriil(BigDecimal kerugianNyata, BigDecimal biayaDikeluarkan, BigDecimal kehilanganPendapatan, BigDecimal keuntunganHilang) {
        this.kerugianNyata = kerugianNyata;
        this.biayaDikeluarkan = biayaDikeluarkan;
        this.kehilanganPendapatan = kehilanganPendapatan;
        this.keuntunganHilang = keuntunganHilang;
    }

    public BigDecimal getTotal() {
        return kerugianNyata.add(biayaDikeluarkan).add(kehilanganPendapatan).add(keuntunganHilang);
    }
}

/**
 * Item tunggal untuk tampilan rincian (baris per baris)
 */
class DetailItem {
    String label;
    String value;
    boolean isHeader; // Bold, no value usually
    boolean isDeduction; // Red color text
    boolean isHighlight; // Bold/Primary color (Subtotals)

    public DetailItem(String label, String value, boolean isHeader, boolean isDeduction, boolean isHighlight) {
        this.label = label;
        this.value = value;
        this.isHeader = isHeader;
        this.isDeduction = isDeduction;
        this.isHighlight = isHighlight;
    }

    // Constructor helper
    public static DetailItem header(String label) {
        return new DetailItem(label, "", true, false, false);
    }

    public static DetailItem item(String label, String value) {
        return new DetailItem(label, value, false, false, false);
    }
    
    public static DetailItem deduction(String label, String value) {
        return new DetailItem(label, value, false, true, false);
    }

    public static DetailItem subtotal(String label, String value) {
        return new DetailItem(label, value, false, false, true);
    }
}


class HasilGantiRugi {
    private final BigDecimal totalAkhir;
    private final List<DetailItem> detailItems; // Changed from String breakdown
    private final String penjelasanHukum;
    private final List<String> dasarHukum;
    private final List<String> rekomendasiTindakan;

    public HasilGantiRugi(BigDecimal totalAkhir, List<DetailItem> detailItems, String penjelasanHukum, List<String> dasarHukum, List<String> rekomendasiTindakan) {
        this.totalAkhir = totalAkhir;
        this.detailItems = detailItems;
        this.penjelasanHukum = penjelasanHukum;
        this.dasarHukum = dasarHukum;
        this.rekomendasiTindakan = rekomendasiTindakan;
    }

    // Getters
    public BigDecimal getTotalAkhir() { return totalAkhir; }
    public List<DetailItem> getDetailItems() { return detailItems; }
    public String getPenjelasanHukum() { return penjelasanHukum; }
    public List<String> getDasarHukum() { return dasarHukum; }
    public List<String> getRekomendasiTindakan() { return rekomendasiTindakan; }
}

public class KalkulatorGantiRugiPMH {

    // Thresholds
    private static final BigDecimal SMALL_LOSS_THRESHOLD = new BigDecimal("10000000"); // 10 juta
    private static final BigDecimal LARGE_LOSS_THRESHOLD = new BigDecimal("100000000"); // 100 juta

    public static String formatCurrency(BigDecimal value) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(localeID);
        return currencyFormat.format(value);
    }

    /**
     * Metode Hitung Utama yang Komprehensif
     */
    public static HasilGantiRugi hitungKomprehensif(
            KategoriKasus kategori,
            RincianMateriil materiil,
            TingkatPenderitaan tingkatPenderitaan, // Untuk kalkulasi immateriil
            TingkatKesalahan tingkatKesalahan, // Pelaku
            double persentaseKontribusiKorban, // 0 - 50% (Contributory Negligence)
            FaktorPenyebab hubunganKausal,
            LocalDate tanggalKejadian, // Untuk hitung bunga
            boolean adaMediasi
    ) {
        List<DetailItem> items = new ArrayList<>();

        // 1. Hitung Materiil Total
        BigDecimal totalMateriil = materiil.getTotal();
        items.add(DetailItem.header("1. KERUGIAN MATERIIL"));
        items.add(DetailItem.item("Kerugian Nyata", formatCurrency(materiil.kerugianNyata)));
        items.add(DetailItem.item("Biaya Dikeluarkan", formatCurrency(materiil.biayaDikeluarkan)));
        items.add(DetailItem.item("Kehilangan Pendapatan", formatCurrency(materiil.kehilanganPendapatan)));
        items.add(DetailItem.item("Keuntungan Hilang", formatCurrency(materiil.keuntunganHilang)));
        items.add(DetailItem.subtotal("Subtotal Materiil", formatCurrency(totalMateriil)));
        
        // Spacer (simulated by empty header logic later or just handled in UI, keeping simple here)

        // 2. Hitung Immateriil
        double faktorImmateriil = 0.0;
        switch (tingkatPenderitaan) {
            case RINGAN: faktorImmateriil = 0.10; break; // 10%
            case SEDANG: faktorImmateriil = 0.25; break; // 25%
            case BERAT: faktorImmateriil = 0.50; break; // 50%
            case SANGAT_BERAT: faktorImmateriil = 1.00; break; // 100%
        }
        
        BigDecimal baseImmateriil = totalMateriil.multiply(BigDecimal.valueOf(faktorImmateriil));
        
        if (kategori == KategoriKasus.PENCEMARAN_NAMA_BAIK) {
             baseImmateriil = baseImmateriil.add(new BigDecimal("10000000"));
        }

        BigDecimal totalImmateriil = baseImmateriil.setScale(2, RoundingMode.HALF_UP);
        
        items.add(DetailItem.header("2. KERUGIAN IMMATERIIL"));
        items.add(DetailItem.item("Tingkat Penderitaan", tingkatPenderitaan.name()));
        if (kategori == KategoriKasus.PENCEMARAN_NAMA_BAIK) {
             items.add(DetailItem.item("Info", "Bobot lebih tinggi untuk Pencemaran Nama Baik"));
        }
        items.add(DetailItem.subtotal("Subtotal Immateriil", formatCurrency(totalImmateriil)));

        // 3. Hitung Bunga Moratoir
        BigDecimal totalBunga = BigDecimal.ZERO;
        long daysDiff = ChronoUnit.DAYS.between(tanggalKejadian, LocalDate.now());
        if (daysDiff > 0) {
            double years = daysDiff / 365.0;
            BigDecimal rate = BigDecimal.valueOf(0.06); 
            totalBunga = totalMateriil.multiply(rate).multiply(BigDecimal.valueOf(years));
        }
        totalBunga = totalBunga.setScale(2, RoundingMode.HALF_UP);

        items.add(DetailItem.header("3. BUNGA MORATOIR (6% p.a)"));
        items.add(DetailItem.item("Durasi", daysDiff + " hari"));
        items.add(DetailItem.subtotal("Subtotal Bunga", formatCurrency(totalBunga)));

        // 4. Total Sementara
        BigDecimal totalSementara = totalMateriil.add(totalImmateriil).add(totalBunga);
        // items.add(DetailItem.subtotal("TOTAL SEMENTARA", formatCurrency(totalSementara)));

        // 5. Faktor Penyesuaian
        BigDecimal currentTotal = totalSementara;
        boolean hasAdjustment = false;
        
        // Collect adjustments first to see if we need the header
        List<DetailItem> adjustmentItems = new ArrayList<>();
        
        if (persentaseKontribusiKorban > 0) {
            BigDecimal potonganKorban = currentTotal.multiply(BigDecimal.valueOf(persentaseKontribusiKorban / 100.0));
            currentTotal = currentTotal.subtract(potonganKorban);
            adjustmentItems.add(DetailItem.deduction("Kontribusi Korban (" + (int)persentaseKontribusiKorban + "%)", "-" + formatCurrency(potonganKorban)));
            hasAdjustment = true;
        }

        if (hubunganKausal == FaktorPenyebab.TIDAK_LANGSUNG) {
            BigDecimal potonganKausal = currentTotal.multiply(BigDecimal.valueOf(0.25));
            currentTotal = currentTotal.subtract(potonganKausal);
            adjustmentItems.add(DetailItem.deduction("Penyebab Tdk Langsung (-25%)", "-" + formatCurrency(potonganKausal)));
            hasAdjustment = true;
        }
        
        if (tingkatKesalahan == TingkatKesalahan.KESENGAJAAN) {
             BigDecimal penalti = currentTotal.multiply(BigDecimal.valueOf(0.15));
             currentTotal = currentTotal.add(penalti);
             adjustmentItems.add(DetailItem.item("Kesengajaan Pelaku (+15%)", "+" + formatCurrency(penalti))); // Not deduction, but additive
             hasAdjustment = true;
        } else if (tingkatKesalahan == TingkatKesalahan.RINGAN) {
             BigDecimal reduksi = currentTotal.multiply(BigDecimal.valueOf(0.10));
             currentTotal = currentTotal.subtract(reduksi);
             adjustmentItems.add(DetailItem.deduction("Kelalaian Ringan (-10%)", "-" + formatCurrency(reduksi)));
             hasAdjustment = true;
        }

        if (hasAdjustment) {
            items.add(DetailItem.header("4. FAKTOR PENYESUAIAN"));
            items.addAll(adjustmentItems);
        }

        BigDecimal totalAkhir = currentTotal.setScale(2, RoundingMode.HALF_UP);
        
        // Construct Dasar Hukum & Rekomendasi
        String penjelasan = "Perhitungan ini didasari pada prinsip ganti rugi aktual (restitutio in integrum) ditambah dengan estimasi immateriil dan bunga moratoir (jika relevan).";
        
        List<String> dasarHukum = new ArrayList<>();
        dasarHukum.add("Pasal 1365 KUHPerdata");
        dasarHukum.add("Pasal 1243 - 1252 KUHPerdata");
        if (totalBunga.compareTo(BigDecimal.ZERO) > 0) {
            dasarHukum.add("Staatsblad 1848 No. 22");
        }
        
        List<String> rekomendasi = generateRekomendasi(totalAkhir, kategori, adaMediasi, tingkatKesalahan);

        return new HasilGantiRugi(totalAkhir, items, penjelasan, dasarHukum, rekomendasi);
    }

    private static List<String> generateRekomendasi(BigDecimal total, KategoriKasus kategori, boolean mediasi, TingkatKesalahan kesalahan) {
        List<String> rek = new ArrayList<>();
        
        if (total.compareTo(SMALL_LOSS_THRESHOLD) <= 0) {
             rek.add("Nilai kerugian KECIL. Utamakan kekeluargaan.");
        } else if (total.compareTo(LARGE_LOSS_THRESHOLD) >= 0) {
             rek.add("Nilai kerugian BESAR. Disarankan didampingi Pengacara.");
        }

        if (!mediasi) {
            rek.add("Lakukan Somasi (Teguran) tertulis minimal 2-3 kali.");
        } 

        if (kesalahan == TingkatKesalahan.KESENGAJAAN) {
             rek.add("Pertimbangkan pelaporan PIDANA (Saling melengkapi).");
        }
        
        return rek;
    }
}
