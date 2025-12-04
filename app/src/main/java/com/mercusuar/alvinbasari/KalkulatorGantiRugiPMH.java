package com.mercusuar.alvinbasari;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Istilah Hukum Penting:
 * - Perbuatan Melawan Hukum (PMH): Perbuatan yang bertentangan dengan hukum, menimbulkan kerugian, dan pelakunya dapat dimintai pertanggungjawaban.
 * - Kerugian Materiil: Kerugian yang dapat dihitung secara finansial (misalnya biaya perbaikan, kehilangan pendapatan).
 * - Kerugian Immateriil: Kerugian yang tidak dapat dihitung secara finansial secara langsung (misalnya penderitaan batin, rasa malu, hilangnya reputasi).
 * - Hubungan Kausal: Hubungan sebab-akibat antara perbuatan melawan hukum dan kerugian yang timbul.
 * - Mediasi: Upaya penyelesaian sengketa di luar pengadilan dengan bantuan pihak ketiga yang netral (mediator).
 */

/**
 * Enum ini saya gunakan untuk merepresentasikan tingkat kesalahan pelaku PMH.
 * Ini penting karena tingkat kesalahan dapat memengaruhi besaran ganti rugi
 * yang harus dibayarkan, sesuai dengan prinsip hukum.
 */
enum TingkatKesalahan {
    RINGAN, // Kelalaian ringan
    BERAT, // Kelalaian berat
    KESENGAJAAN // Perbuatan yang disengaja
}

/**
 * Enum ini saya gunakan untuk mengidentifikasi apakah hubungan kausal
 * antara perbuatan dan kerugian bersifat langsung atau tidak langsung.
 * Faktor ini juga bisa memengaruhi penentuan besaran ganti rugi.
 */
enum FaktorPenyebab {
    LANGSUNG, // Kerugian terjadi secara langsung akibat perbuatan
    TIDAK_LANGSUNG // Kerugian terjadi tidak secara langsung, ada perantara atau faktor lain
}

/**
 * Kelas ini saya gunakan sebagai model data (data class) untuk membungkus
 * semua hasil perhitungan ganti rugi PMH. Tujuannya adalah agar hasil
 * perhitungan dapat dikirimkan secara terstruktur dari kelas logika
 * ke kelas Activity untuk ditampilkan. Ini membantu menjaga kode tetap rapi
 * dan mudah dipahami.
 */
class HasilGantiRugi {
    // Variabel-variabel ini akan menyimpan semua informasi hasil perhitungan.
    private final BigDecimal totalGantiRugi;
    private final String detailPerhitungan;
    private final String penjelasanHukum;
    private final List<String> dasarHukum;
    private final List<String> rekomendasiTindakan;

    /**
     * Konstruktor untuk membuat objek HasilGantiRugi.
     * @param totalGantiRugi Total nilai ganti rugi yang sudah disesuaikan.
     * @param detailPerhitungan Rincian langkah-langkah perhitungan.
     * @param penjelasanHukum Penjelasan singkat mengenai dasar hukum PMH.
     * @param dasarHukum Daftar pasal atau yurisprudensi yang relevan.
     * @param rekomendasiTindakan Saran tindakan hukum yang bisa diambil.
     */
    public HasilGantiRugi(
            BigDecimal totalGantiRugi,
            String detailPerhitungan,
            String penjelasanHukum,
            List<String> dasarHukum,
            List<String> rekomendasiTindakan) {
        this.totalGantiRugi = totalGantiRugi;
        this.detailPerhitungan = detailPerhitungan;
        this.penjelasanHukum = penjelasanHukum;
        this.dasarHukum = dasarHukum;
        this.rekomendasiTindakan = rekomendasiTindakan;
    }

    /**
     * Metode ini saya gunakan untuk memformat semua data hasil perhitungan
     * menjadi sebuah string yang rapi dan mudah dibaca. Ini akan menjadi
     * output yang ditampilkan di antarmuka pengguna.
     * Saya menggunakan NumberFormat untuk memformat mata uang agar sesuai
     * dengan standar Indonesia (Rp).
     * @return String laporan hasil perhitungan ganti rugi PMH.
     */
    public String toFormattedString() {
        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(localeID);

        StringBuilder sb = new StringBuilder();
        sb.append("=== HASIL PERHITUNGAN GANTI RUGI PMH ===\n");
        sb.append("Total Ganti Rugi: ").append(currencyFormat.format(totalGantiRugi)).append("\n");
        sb.append("\n--- Detail Perhitungan ---\n");
        sb.append(detailPerhitungan).append("\n");
        sb.append("\n--- Penjelasan Hukum ---\n");
        sb.append(penjelasanHukum).append("\n");
        sb.append("\n--- Dasar Hukum ---\n");
        dasarHukum.forEach(s -> sb.append("- ").append(s).append("\n"));
        sb.append("\n--- Rekomendasi Tindakan Hukum ---\n");
        rekomendasiTindakan.forEach(s -> sb.append("- ").append(s).append("\n"));
        sb.append("==========================================\n");
        sb.append("\n*Disclaimer: Perhitungan ini adalah simulasi dan bukan merupakan nasihat hukum. Konsultasikan dengan profesional hukum untuk kasus spesifik Anda.");
        return sb.toString();
    }
}

public class KalkulatorGantiRugiPMH {

    private static final BigDecimal SMALL_LOSS_THRESHOLD = new BigDecimal("10000000"); // Rp 10.000.000
    private static final BigDecimal LARGE_LOSS_THRESHOLD = new BigDecimal("50000000"); // Rp 50.000.000

    /**
     * Metode utama untuk menghitung simulasi ganti rugi akibat Perbuatan Melawan Hukum (PMH).
     * Saya merancang metode ini agar dapat menerima berbagai parameter input
     * yang memengaruhi besaran ganti rugi, sesuai dengan prinsip hukum PMH.
     *
     * @param kerugianMateriil Jumlah kerugian yang dapat dihitung secara finansial (misal: biaya pengobatan, perbaikan).
     * @param kerugianImmateriil Jumlah kerugian non-finansial yang diestimasi (misal: penderitaan, nama baik).
     * @param tingkatKesalahan Tingkat kesalahan pelaku (Ringan, Berat, Kesengajaan).
     * @param faktorPenyebab Apakah kerugian disebabkan langsung atau tidak langsung oleh perbuatan.
     * @param adaMediasi Status apakah sudah ada upaya mediasi sebelumnya.
     * @return Objek HasilGantiRugi yang berisi total ganti rugi, detail, penjelasan hukum, dan rekomendasi.
     */
    public static HasilGantiRugi hitungGantiRugi(
            BigDecimal kerugianMateriil,
            BigDecimal kerugianImmateriil,
            TingkatKesalahan tingkatKesalahan,
            FaktorPenyebab faktorPenyebab,
            boolean adaMediasi
    ) {
        // Menghitung total awal dari kerugian materiel dan immateriil.
        BigDecimal totalAwal = kerugianMateriil.add(kerugianImmateriil);
        BigDecimal totalGantiRugi = totalAwal; // Inisialisasi total ganti rugi dengan total awal.
        StringBuilder detail = new StringBuilder(); // Untuk membangun detail perhitungan yang akan ditampilkan.

        detail.append("Kerugian Materiil: ").append(formatCurrency(kerugianMateriil)).append("\n");
        detail.append("Kerugian Immateriil: ").append(formatCurrency(kerugianImmateriil)).append("\n");
        detail.append("Total Awal: ").append(formatCurrency(totalAwal)).append("\n");

        // --- LOGIKA PENYESUAIAN BERDASARKAN TINGKAT KESALAHAN ---
        // Saya menerapkan penyesuaian ini untuk mensimulasikan bagaimana tingkat kesalahan
        // dapat memengaruhi besaran ganti rugi di mata hukum.
        detail.append("Tingkat Kesalahan: ").append(tingkatKesalahan.name()).append("\n");
        if (tingkatKesalahan == TingkatKesalahan.RINGAN) {
            // Jika kelalaian ringan, ada pengurangan 25% dari total ganti rugi.
            totalGantiRugi = totalGantiRugi.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
            detail.append("  -> Pengurangan 25% karena kelalaian ringan. Total setelah penyesuaian: ").append(formatCurrency(totalGantiRugi)).append("\n");
        } else if (tingkatKesalahan == TingkatKesalahan.KESENGAJAAN) {
            // Jika ada unsur kesengajaan, saya tambahkan penalti moral 10%.
            totalGantiRugi = totalGantiRugi.multiply(new BigDecimal("1.10")).setScale(2, RoundingMode.HALF_UP);
            detail.append("  -> Penambahan penalti moral 10% karena kesengajaan. Total setelah penyesuaian: ").append(formatCurrency(totalGantiRugi)).append("\n");
        }

        // --- LOGIKA PENYESUAIAN BERDASARKAN FAKTOR PENYEBAB ---
        // Penyesuaian ini mensimulasikan pengaruh hubungan kausal terhadap ganti rugi.
        detail.append("Faktor Penyebab: ").append(faktorPenyebab.name()).append("\n");
        if (faktorPenyebab == FaktorPenyebab.TIDAK_LANGSUNG) {
            // Jika faktor penyebab tidak langsung, ada reduksi 25%.
            totalGantiRugi = totalGantiRugi.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
            detail.append("  -> Reduksi 25% karena faktor penyebab tidak langsung. Total setelah penyesuaian: ").append(formatCurrency(totalGantiRugi)).append("\n");
        }

        // Penjelasan hukum singkat mengenai PMH.
        String penjelasan = "Perbuatan ini memenuhi unsur Perbuatan Melawan Hukum (PMH) berdasarkan Pasal 1365 Kitab Undang-Undang Hukum Perdata (KUHPerdata) karena terdapat: perbuatan, kesalahan, kerugian, dan hubungan kausal.";

        // Daftar dasar hukum yang relevan.
        List<String> dasarHukum = Arrays.asList(
                "Pasal 1365 KUHPerdata: Setiap perbuatan melawan hukum yang menimbulkan kerugian pada orang lain, mewajibkan orang yang karena kesalahannya menerbitkan kerugian itu, mengganti kerugian tersebut.",
                "Pasal 1366 KUHPerdata: Setiap orang bertanggung jawab tidak saja atas kerugian yang disebabkan perbuatannya, melainkan juga atas kerugian yang disebabkan kelalaiannya atau kurang hati-hatinya.",
                "Pasal 1367 KUHPerdata: Seseorang tidak hanya bertanggung jawab atas kerugian yang disebabkan perbuatannya sendiri, melainkan juga atas kerugian yang disebabkan perbuatan orang-orang yang menjadi tanggungannya, atau disebabkan barang-barang yang berada di bawah pengawasannya.",
                "Yurisprudensi Mahkamah Agung No. 3169 K/Pdt/1984 tentang unsur-unsur PMH dan ganti rugi."
        );

        // Memanggil metode helper untuk mendapatkan rekomendasi tindakan hukum.
        List<String> rekomendasiTindakan = getRekomendasiTindakan(
                totalGantiRugi, tingkatKesalahan, adaMediasi
        );

        // Mengembalikan objek HasilGantiRugi yang berisi semua informasi.
        return new HasilGantiRugi(
                totalGantiRugi,
                detail.toString(),
                penjelasan,
                dasarHukum,
                rekomendasiTindakan
        );
    }

    /**
     * Metode helper ini saya gunakan untuk memberikan rekomendasi tindakan hukum
     * yang relevan berdasarkan hasil perhitungan ganti rugi dan beberapa faktor lainnya.
     * Rekomendasi ini bersifat dinamis agar lebih sesuai dengan skenario yang disimulasikan.
     *
     * @param totalGantiRugi Total nilai ganti rugi yang telah dihitung.
     * @param tingkatKesalahan Tingkat kesalahan pelaku.
     * @param adaMediasi Status apakah sudah ada upaya mediasi.
     * @return Daftar rekomendasi tindakan hukum.
     */
    private static List<String> getRekomendasiTindakan(
            BigDecimal totalGantiRugi,
            TingkatKesalahan tingkatKesalahan,
            boolean adaMediasi
    ) {
        // Logika untuk memberikan rekomendasi berdasarkan ambang batas kerugian
        // dan tingkat kesalahan serta status mediasi.
        if (totalGantiRugi.compareTo(SMALL_LOSS_THRESHOLD) < 0 && !adaMediasi) {
            return Arrays.asList(
                    "Upayakan penyelesaian secara non-litigasi (mediasi atau negosiasi) terlebih dahulu, mengingat nilai kerugian yang relatif kecil dan belum adanya upaya mediasi.",
                    "Kirimkan somasi (teguran resmi) kepada pihak pelaku PMH."
            );
        } else if (totalGantiRugi.compareTo(LARGE_LOSS_THRESHOLD) > 0 && tingkatKesalahan == TingkatKesalahan.KESENGAJAAN) {
            return Arrays.asList(
                    "Disarankan untuk mengajukan gugatan ganti rugi ke Pengadilan Negeri, mengingat nilai kerugian yang besar dan adanya unsur kesengajaan dari pelaku PMH.",
                    "Kumpulkan bukti-bukti yang kuat untuk mendukung gugatan Anda."
            );
        } else {
            return Arrays.asList(
                    "Pertimbangkan untuk melakukan mediasi atau negosiasi dengan pihak pelaku PMH.",
                    "Jika tidak tercapai kesepakatan, konsultasikan dengan advokat untuk opsi hukum lebih lanjut, termasuk kemungkinan gugatan perdata.",
                    "Kumpulkan semua bukti terkait perbuatan dan kerugian yang timbul."
            );
        }
    }

    /**
     * Metode helper ini saya buat untuk memformat nilai BigDecimal menjadi
     * representasi mata uang Rupiah (IDR) yang mudah dibaca.
     * Ini penting untuk konsistensi tampilan angka di seluruh aplikasi.
     * @param value Nilai BigDecimal yang akan diformat.
     * @return String representasi mata uang.
     */
    private static String formatCurrency(BigDecimal value) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(localeID);
        return currencyFormat.format(value);
    }


}
