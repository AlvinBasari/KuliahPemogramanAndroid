package com.mercusuar.alvinbasari;

import java.util.List;

/**
 * Data class untuk menampung hasil perhitungan waris secara terstruktur.
 * Digunakan untuk menampilkan hasil dalam format card-based pada UI.
 */
public class HasilWaris {
    private final double totalHarta;
    private final String kasusKhusus; // null if no special case
    private final List<AhliWarisItem> daftarAhliWaris;
    private final double sisaHarta;
    private final boolean sisaKeBaitulMaal;
    
    public HasilWaris(double totalHarta, String kasusKhusus, List<AhliWarisItem> daftarAhliWaris, double sisaHarta, boolean sisaKeBaitulMaal) {
        this.totalHarta = totalHarta;
        this.kasusKhusus = kasusKhusus;
        this.daftarAhliWaris = daftarAhliWaris;
        this.sisaHarta = sisaHarta;
        this.sisaKeBaitulMaal = sisaKeBaitulMaal;
    }
    
    public double getTotalHarta() { return totalHarta; }
    public String getKasusKhusus() { return kasusKhusus; }
    public List<AhliWarisItem> getDaftarAhliWaris() { return daftarAhliWaris; }
    public double getSisaHarta() { return sisaHarta; }
    public boolean isSisaKeBaitulMaal() { return sisaKeBaitulMaal; }
    
    /**
     * Inner class untuk setiap ahli waris
     */
    public static class AhliWarisItem {
        private final String nama;
        private final String emoji;
        private final String porsi;
        private final int jumlah;
        private final double totalBagian;
        
        public AhliWarisItem(String nama, String emoji, String porsi, int jumlah, double totalBagian) {
            this.nama = nama;
            this.emoji = emoji;
            this.porsi = porsi;
            this.jumlah = jumlah;
            this.totalBagian = totalBagian;
        }
        
        public String getNama() { return nama; }
        public String getEmoji() { return emoji; }
        public String getPorsi() { return porsi; }
        public int getJumlah() { return jumlah; }
        public double getTotalBagian() { return totalBagian; }
        
        public double getBagianPerOrang() {
            return jumlah > 0 ? totalBagian / jumlah : 0;
        }
    }
}
