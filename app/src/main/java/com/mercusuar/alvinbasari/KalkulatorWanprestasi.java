package com.mercusuar.alvinbasari;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Istilah Hukum Penting:
 * - Wanprestasi: Pelanggaran atau kelalaian debitur dalam memenuhi kewajiban yang telah disepakati dalam suatu perjanjian.
 * - Debitur: Pihak yang berutang atau memiliki kewajiban.
 * - Kreditur: Pihak yang berpiutang atau memiliki hak tagih.
 * - Somasi: Teguran atau peringatan resmi kepada debitur untuk segera memenuhi kewajiban atau peringatan resmi.
 * - Bunga Moratoir: Bunga yang terutang karena debitur lalai membayar utang uang, dihitung sejak tanggal gugatan diajukan ke pengadilan.
 * - Staatsblad: Lembaran Negara Hindia Belanda, di mana beberapa peraturan lama masih berlaku sebagai hukum positif di Indonesia.
 */

enum PeriodeDenda {
    HARIAN,
    MINGGUAN,
    BULANAN,
    TAHUNAN
}

 class HasilPerhitungan {
    private final BigDecimal totalDenda;
    private final String detailPerhitungan;
    private final String penjelasanHukum;
    private final List<String> dasarHukum;
    private final List<String> rekomendasiTindakan;

    public HasilPerhitungan(
            BigDecimal totalDenda,
            String detailPerhitungan,
            String penjelasanHukum,
            List<String> dasarHukum,
            List<String> rekomendasiTindakan) {
        this.totalDenda = totalDenda;
        this.detailPerhitungan = detailPerhitungan;
        this.penjelasanHukum = penjelasanHukum;
        this.dasarHukum = dasarHukum;
        this.rekomendasiTindakan = rekomendasiTindakan;
    }

    public String toFormattedString() {
        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(localeID);

        StringBuilder sb = new StringBuilder();
        sb.append("=== HASIL PERHITUNGAN DENDA WANPRESTASI ===\n");
        sb.append("Total Denda: ").append(currencyFormat.format(totalDenda)).append("\n");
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
    
    // Getter methods untuk akses individual fields
    public BigDecimal getTotalDenda() {
        return totalDenda;
    }
    
    public String getDetailPerhitungan() {
        return detailPerhitungan;
    }
    
    public String getPenjelasanHukum() {
        return penjelasanHukum;
    }
    
    public List<String> getDasarHukum() {
        return dasarHukum;
    }
    
    public List<String> getRekomendasiTindakan() {
        return rekomendasiTindakan;
    }
}

public class KalkulatorWanprestasi {

    private static final double BUNGA_MORATOIR_TAHUNAN = 0.06; // 6% per tahun

    /**
     * Menghitung denda wanprestasi berdasarkan klausul denda dalam kontrak.
     *
     * @param pokokUtang Jumlah utang pokok.
     * @param persentaseDenda Persentase denda sesuai kontrak (misal: 0.1 untuk 0.1%).
     * @param periodeDenda Jenis periode denda (Harian, Mingguan, Bulanan, Tahunan).
     * @param tanggalJatuhTempo Tanggal seharusnya kewajiban dipenuhi.
     * @param tanggalPerhitungan Tanggal saat denda dihitung.
     */
    public static HasilPerhitungan hitungDendaKontraktual(
            BigDecimal pokokUtang,
            double persentaseDenda,
            PeriodeDenda periodeDenda,
            LocalDate tanggalJatuhTempo,
            LocalDate tanggalPerhitungan
    ) {
        if (tanggalPerhitungan.isBefore(tanggalJatuhTempo)) {
            return new HasilPerhitungan(BigDecimal.ZERO, "Tidak ada keterlambatan.", "", Arrays.asList(), Arrays.asList());
        }

        BigDecimal dendaPerPeriode = pokokUtang.multiply(BigDecimal.valueOf(persentaseDenda / 100));
        long jumlahPeriode;
        String namaPeriode;

        switch (periodeDenda) {
            case HARIAN:
                jumlahPeriode = ChronoUnit.DAYS.between(tanggalJatuhTempo, tanggalPerhitungan);
                namaPeriode = "Hari";
                break;
            case MINGGUAN:
                jumlahPeriode = ChronoUnit.WEEKS.between(tanggalJatuhTempo, tanggalPerhitungan);
                namaPeriode = "Minggu";
                break;
            case BULANAN:
                jumlahPeriode = ChronoUnit.MONTHS.between(tanggalJatuhTempo, tanggalPerhitungan);
                namaPeriode = "Bulan";
                break;
            case TAHUNAN:
                jumlahPeriode = ChronoUnit.YEARS.between(tanggalJatuhTempo, tanggalPerhitungan);
                namaPeriode = "Tahun";
                break;
            default:
                jumlahPeriode = 0;
                namaPeriode = "";
        }

        BigDecimal totalDenda = dendaPerPeriode.multiply(BigDecimal.valueOf(jumlahPeriode));

        String detail = String.format(
                "Pokok Utang: %s\n" +
                        "Denda Kontrak: %.1f%% per %s\n" +
                        "Tanggal Jatuh Tempo: %s\n" +
                        "Tanggal Perhitungan: %s\n" +
                        "Lama Keterlambatan: %d %s\n" +
                        "Denda per Periode: %s\n" +
                        "Total Denda: %d x %s = %s",
                formatCurrency(pokokUtang),
                persentaseDenda,
                periodeDenda.name().toLowerCase(),
                tanggalJatuhTempo,
                tanggalPerhitungan,
                jumlahPeriode,
                namaPeriode,
                formatCurrency(dendaPerPeriode),
                jumlahPeriode,
                formatCurrency(dendaPerPeriode),
                formatCurrency(totalDenda)
        );

        String penjelasan = "Perhitungan ini didasarkan pada klausul denda yang disepakati dalam perjanjian (kontrak). Asas kebebasan berkontrak dalam Pasal 1338 KUHPerdata menyatakan bahwa semua persetujuan yang dibuat secara sah berlaku sebagai undang-undang bagi mereka yang membuatnya. Oleh karena itu, denda yang diperjanjikan menjadi kewajiban yang harus dibayar oleh debitur yang melakukan wanprestasi.";

        return new HasilPerhitungan(
                totalDenda,
                detail,
                penjelasan,
                Arrays.asList(
                        "Pasal 1338 Kitab Undang-Undang Hukum Perdata (KUHPerdata) tentang asas kebebasan berkontrak.",
                        "Pasal 1243 KUHPerdata tentang ganti rugi akibat wanprestasi.",
                        "Klausul denda dalam perjanjian yang bersangkutan."
                ),
                rekomendasiUmum()
        );
    }

    /**
     * Menghitung bunga moratoir jika tidak ada klausul denda dalam kontrak.
     *
     * @param pokokUtang Jumlah utang pokok.
     * @param tanggalGugatanDiajukan Tanggal gugatan wanprestasi didaftarkan di pengadilan.
     * @param tanggalPutusanAtauPerhitungan Tanggal putusan atau tanggal perhitungan saat ini.
     */
    public static HasilPerhitungan hitungBungaMoratoir(
            BigDecimal pokokUtang,
            LocalDate tanggalGugatanDiajukan,
            LocalDate tanggalPutusanAtauPerhitungan
    ) {
        if (tanggalPutusanAtauPerhitungan.isBefore(tanggalGugatanDiajukan)) {
            return new HasilPerhitungan(BigDecimal.ZERO, "Perhitungan bunga dimulai sejak gugatan diajukan.", "", Arrays.asList(), Arrays.asList());
        }

        long jumlahHari = ChronoUnit.DAYS.between(tanggalGugatanDiajukan, tanggalPutusanAtauPerhitungan);
        BigDecimal bungaPerTahun = pokokUtang.multiply(BigDecimal.valueOf(BUNGA_MORATOIR_TAHUNAN));
        BigDecimal totalBunga = bungaPerTahun.multiply(BigDecimal.valueOf(jumlahHari))
                .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_UP);

        String detail = String.format(
                "Pokok Utang: %s\n" +
                        "Bunga Moratoir: %.0f%% per Tahun\n" +
                        "Tanggal Gugatan Diajukan: %s\n" +
                        "Tanggal Perhitungan: %s\n" +
                        "Lama Periode Bunga: %d Hari\n" +
                        "Bunga per Tahun: %s\n" +
                        "Total Bunga: (%d / 365) x %s = %s",
                formatCurrency(pokokUtang),
                (BUNGA_MORATOIR_TAHUNAN * 100),
                tanggalGugatanDiajukan,
                tanggalPutusanAtauPerhitungan,
                jumlahHari,
                formatCurrency(bungaPerTahun),
                jumlahHari,
                formatCurrency(bungaPerTahun),
                formatCurrency(totalBunga)
        );

        String penjelasan = "Jika tidak ada ketentuan denda dalam kontrak, kreditur berhak atas bunga moratoir sebagai ganti rugi atas keterlambatan pembayaran utang uang. Berdasarkan Staatsblad 1848 No. 22, besaran bunga yang berlaku adalah 6% per tahun. Penting untuk dicatat, bunga ini dihitung sejak tanggal gugatan diajukan ke pengadilan, bukan sejak tanggal jatuh tempo kontrak. Hal ini karena bunga moratoir berfungsi sebagai kompensasi atas keterlambatan selama proses hukum berlangsung.";

        return new HasilPerhitungan(
                totalBunga,
                detail,
                penjelasan,
                Arrays.asList(
                        "Pasal 1250 Kitab Undang-Undang Hukum Perdata (KUHPerdata) tentang bunga moratoir untuk kewajiban membayar sejumlah uang.",
                        "Staatsblad 1848 No. 22 yang menetapkan bunga moratoir sebesar 6% per tahun."
                ),
                rekomendasiUmum()
        );
    }

    private static List<String> rekomendasiUmum() {
        return Arrays.asList(
                "Mengirimkan Somasi (Teguran Resmi): Sebelum menempuh jalur hukum, kirimkan somasi kepada debitur untuk memberikan kesempatan terakhir pemenuhan kewajiban.",
                "Negosiasi atau Mediasi: Upayakan penyelesaian secara damai melalui negosiasi atau dengan bantuan mediator bersertifikat.",
                "Mengajukan Gugatan Perdata: Jika somasi dan negosiasi gagal, ajukan gugatan wanprestasi ke Pengadilan Negeri yang berwenang untuk menuntut pemenuhan kewajiban beserta denda/bunganya."
        );
    }

    private static String formatCurrency(BigDecimal value) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(localeID);
        return currencyFormat.format(value);
    }


}
