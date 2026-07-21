package com.mercusuar.alvinbasari;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Kelas ini saya buat sebagai "otak" utama untuk melakukan semua perhitungan waris
 * sesuai dengan kaidah Fiqh Islam dan Kompilasi Hukum Islam (KHI) di Indonesia.
 * Di sini saya mengimplementasikan logika untuk menangani berbagai kasus,
 * termasuk 'Aul (ketika total bagian melebihi 1), Radd (pengembalian sisa harta),
 * dan Muqasamah (kasus kakek bersama saudara).
 */
public class HitungWaris {

    // Variabel untuk menyimpan hasil akhir perhitungan nominal dan porsi.
    private Map<String, Double> hasilBagian;
    private Map<String, String> porsiBagian;
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    /**
     * Ini adalah metode utama yang saya panggil dari WarisActivity untuk menjalankan
     * seluruh proses perhitungan waris.
     *
     * @param totalHarta Total harta warisan yang akan dibagi.
     * @param adaSuami Status keberadaan suami.
     * @param jumlahIstri Jumlah istri (0-4).
     * @param adaAyah Status keberadaan ayah.
     * @param adaIbu Status keberadaan ibu.
     * @param adaKakek Status keberadaan kakek.
     * @param anakLaki Jumlah anak laki-laki.
     * @param anakPerempuan Jumlah anak perempuan.
     * @param saudaraLkKandung Jumlah saudara laki-laki sekandung.
     * @param saudaraPrKandung Jumlah saudara perempuan sekandung.
     * @param saudaraLkSeayah Jumlah saudara laki-laki seayah.
     * @param saudaraPrSeayah Jumlah saudara perempuan seayah.
     * @param saudaraLkSeibu Jumlah saudara laki-laki seibu.
     * @param saudaraPrSeibu Jumlah saudara perempuan seibu.
     * @param paman Jumlah paman.
     * @param sepupu Jumlah sepupu.
     * @return String yang berisi hasil perhitungan waris yang sudah diformat.
     */
    public String hitung(double totalHarta,
                         boolean adaSuami, int jumlahIstri, boolean adaAyah, boolean adaIbu, boolean adaKakek, boolean adaNenek,
                         int anakLaki, int anakPerempuan, int cucuLaki, int cucuPerempuan,
                         int saudaraLkKandung, int saudaraPrKandung,
                         int saudaraLkSeayah, int saudaraPrSeayah,
                         int saudaraLkSeibu, int saudaraPrSeibu,
                         int paman, int sepupu) {

        this.hasilBagian = new HashMap<>();
        this.porsiBagian = new HashMap<>();
        StringBuilder output = new StringBuilder();
        output.append("💰 HASIL PERHITUNGAN WARIS\n");
        output.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        output.append("📊 Total Harta Warisan:\n");
        output.append("   ").append(formatRupiah.format(totalHarta)).append("\n\n");
        double sisaHarta;

        if (adaSuami && jumlahIstri > 0) return "Error: Suami dan Istri tidak bisa dipilih bersamaan.";
        if (jumlahIstri < 0 || jumlahIstri > 4) return "Error: Jumlah istri tidak valid.";


        // --- LANGKAH 1.5: PENANGANAN KASUS KHUSUS (UMARIYYATAIN/GHARRAWIYYAIN) ---
        boolean isUmariyyatain = adaIbu && adaAyah && (adaSuami || jumlahIstri > 0) &&
                                 anakLaki == 0 && anakPerempuan == 0 &&
                                 saudaraLkKandung == 0 && saudaraPrKandung == 0 &&
                                 saudaraLkSeayah == 0 && saudaraPrSeayah == 0 &&
                                 saudaraLkSeibu == 0 && saudaraPrSeibu == 0 &&
                                 paman == 0 && sepupu == 0;

        if (isUmariyyatain) {
            output.append("⚠️ Kasus Khusus: Umariyyatain\n");
            output.append("   (Ibu mendapat 1/3 dari sisa)\n\n");
            if (adaSuami) {
                double bagianSuami = totalHarta / 2.0;
                double sisaSetelahSuami = totalHarta - bagianSuami;
                double bagianIbu = sisaSetelahSuami / 3.0;
                double bagianAyah = sisaSetelahSuami - bagianIbu;

                output.append("Bagian Suami: 1/2 -> ").append(formatRupiah.format(bagianSuami)).append("\n");
                output.append("Bagian Ibu: 1/3 Sisa -> ").append(formatRupiah.format(bagianIbu)).append("\n");
                output.append("Bagian Ayah: Sisa -> ").append(formatRupiah.format(bagianAyah)).append("\n");
            } else { // jumlahIstri > 0
                double bagianIstriTotal = totalHarta / 4.0;
                double sisaSetelahIstri = totalHarta - bagianIstriTotal;
                double bagianIbu = sisaSetelahIstri / 3.0;
                double bagianAyah = sisaSetelahIstri - bagianIbu;

                if (jumlahIstri == 1) {
                    output.append("Bagian Istri: 1/4 -> ").append(formatRupiah.format(bagianIstriTotal)).append("\n");
                } else {
                    output.append("Total Bagian ").append(jumlahIstri).append(" Istri: 1/4 -> ").append(formatRupiah.format(bagianIstriTotal))
                          .append("\n (Masing-masing Istri: ").append(formatRupiah.format(bagianIstriTotal / jumlahIstri)).append(")\n");
                }
                output.append("Bagian Ibu: 1/3 Sisa -> ").append(formatRupiah.format(bagianIbu)).append("\n");
                output.append("Bagian Ayah: Sisa -> ").append(formatRupiah.format(bagianAyah)).append("\n");
            }
            output.append("\nTidak ada sisa harta.\n");
            return output.toString();
        }

        // --- LANGKAH 1: PROSES HIJAB (PENGHALANGAN) ---
        boolean adaAnakLaki = anakLaki > 0;
        boolean adaAnak = adaAnakLaki || anakPerempuan > 0;
        boolean adaCucuLaki = cucuLaki > 0;
        boolean adaCucu = adaCucuLaki || cucuPerempuan > 0;
        boolean adaFar3 = adaAnak || adaCucu; // Keturunan (far3) untuk menentukan bagian

        if (adaAnakLaki) {
            adaKakek = false; paman = sepupu = 0;
            cucuLaki = cucuPerempuan = 0; // Anak laki-laki menghalangi cucu
            saudaraLkKandung = saudaraPrKandung = saudaraLkSeayah = saudaraPrSeayah = saudaraLkSeibu = saudaraPrSeibu = 0;
        }
        if (adaAyah) {
            adaKakek = false; paman = sepupu = 0;
            saudaraLkKandung = saudaraPrKandung = saudaraLkSeayah = saudaraPrSeayah = saudaraLkSeibu = saudaraPrSeibu = 0;
        }
        // Nenek terhalang oleh Ibu
        if (adaIbu) {
            adaNenek = false;
        }
        if (adaKakek) { paman = sepupu = 0; }
        if (saudaraLkKandung > 0 || saudaraPrKandung > 0) { saudaraLkSeayah = saudaraPrSeayah = 0; }
        if (saudaraLkKandung > 0 || saudaraLkSeayah > 0) { paman = sepupu = 0; }
        if (paman > 0) { sepupu = 0; }

        // --- LANGKAH 2: HITUNG SEMUA PORSI TETAP (DZAWIL FURUDH) ---
        Map<String, Double> porsiFurudh = new HashMap<>();
        Map<String, String> porsiFurudhStr = new HashMap<>();
        Map<String, Double> porsiRadd = new HashMap<>(); // Pindahkan deklarasi ke sini agar terbaca di finalisasi

        if (adaSuami) { porsiFurudh.put("Suami", adaFar3 ? 1.0/4.0 : 1.0/2.0); porsiFurudhStr.put("Suami", adaFar3 ? "1/4" : "1/2"); }
        if (jumlahIstri > 0) { porsiFurudh.put("Istri", adaFar3 ? 1.0/8.0 : 1.0/4.0); porsiFurudhStr.put("Istri", adaFar3 ? "1/8" : "1/4"); }
        int totalSaudara = saudaraLkKandung + saudaraPrKandung + saudaraLkSeayah + saudaraPrSeayah + saudaraLkSeibu + saudaraPrSeibu;
        if (adaIbu) { porsiFurudh.put("Ibu", (adaFar3 || totalSaudara >= 2) ? 1.0/6.0 : 1.0/3.0); porsiFurudhStr.put("Ibu", (adaFar3 || totalSaudara >= 2) ? "1/6" : "1/3"); }
        // Nenek mendapat 1/6 jika tidak ada Ibu
        if (adaNenek && !adaIbu) { porsiFurudh.put("Nenek", 1.0/6.0); porsiFurudhStr.put("Nenek", "1/6"); }
        if (adaAyah && adaFar3) { porsiFurudh.put("Ayah", 1.0/6.0); porsiFurudhStr.put("Ayah", "1/6"); }
        if (adaKakek && adaFar3) { porsiFurudh.put("Kakek", 1.0/6.0); porsiFurudhStr.put("Kakek", "1/6"); }
        if (!adaAnakLaki && anakPerempuan > 0) { porsiFurudh.put("Anak Perempuan", anakPerempuan == 1 ? 1.0/2.0 : 2.0/3.0); porsiFurudhStr.put("Anak Perempuan", anakPerempuan == 1 ? "1/2" : "2/3"); }
        // Cucu perempuan dari anak laki-laki: 1/6 jika ada 1 anak perempuan, atau 1/2 jika tidak ada anak perempuan
        if (!adaAnakLaki && !adaCucuLaki && cucuPerempuan > 0) {
            if (anakPerempuan == 1) {
                porsiFurudh.put("Cucu Perempuan", 1.0/6.0); porsiFurudhStr.put("Cucu Perempuan", "1/6 (pelengkap 2/3)");
            } else if (anakPerempuan == 0) {
                porsiFurudh.put("Cucu Perempuan", cucuPerempuan == 1 ? 1.0/2.0 : 2.0/3.0); porsiFurudhStr.put("Cucu Perempuan", cucuPerempuan == 1 ? "1/2" : "2/3");
            }
        }
        boolean furudhSaudaraPr = !adaAnak && !adaAyah && !adaKakek;
        if (furudhSaudaraPr && saudaraLkKandung == 0 && saudaraPrKandung > 0) { porsiFurudh.put("Saudara Pr Kandung", saudaraPrKandung == 1 ? 1.0/2.0 : 2.0/3.0); porsiFurudhStr.put("Saudara Pr Kandung", saudaraPrKandung == 1 ? "1/2" : "2/3"); }
        // Takmilah: Jatah 1/6 untuk sdr Pr Seayah jika ada satu sdr Pr Kandung (yg sudah ambil 1/2)
        if (furudhSaudaraPr && saudaraLkKandung == 0 && saudaraPrKandung == 1 && saudaraLkSeayah == 0 && saudaraPrSeayah > 0) {
            porsiFurudh.put("Saudara Pr Seayah", 1.0/6.0);
            porsiFurudhStr.put("Saudara Pr Seayah", "1/6 (pelengkap 2/3)");
        } else if (furudhSaudaraPr && saudaraLkKandung == 0 && saudaraPrKandung == 0 && saudaraLkSeayah == 0 && saudaraPrSeayah > 0) { porsiFurudh.put("Saudara Pr Seayah", saudaraPrSeayah == 1 ? 1.0/2.0 : 2.0/3.0); porsiFurudhStr.put("Saudara Pr Seayah", saudaraPrSeayah == 1 ? "1/2" : "2/3"); }
        int totalSaudaraSeibu = saudaraLkSeibu + saudaraPrSeibu;
        if (!adaAnak && !adaAyah && !adaKakek && totalSaudaraSeibu > 0) { porsiFurudh.put("Saudara Seibu", totalSaudaraSeibu == 1 ? 1.0/6.0 : 1.0/3.0); porsiFurudhStr.put("Saudara Seibu", totalSaudaraSeibu == 1 ? "1/6" : "1/3"); }

        double totalPorsi = porsiFurudh.values().stream().mapToDouble(d -> d).sum();

        // --- LANGKAH 3: PENENTUAN JALUR KALKULASI ('AUL, ASHABAH, ATAU RADD) ---
        if (totalPorsi > 1.0000001) {
            // --- JALUR A: KASUS 'AUL ---
            output.append("-> Terjadi kasus 'AUL (total bagian > 100%), semua bagian dikurangi secara proporsional.\n\n");
            for (Map.Entry<String, Double> entry : porsiFurudh.entrySet()) {
                String nama = entry.getKey();
                double porsiAwal = entry.getValue();
                double nilaiFinal = (porsiAwal / totalPorsi) * totalHarta;
                hasilBagian.put(nama, nilaiFinal);
                porsiBagian.put(nama, porsiFurudhStr.get(nama) + " ('Aul)");
            }
        } else {
            // --- JALUR B: KASUS NORMAL (ASHABAH ATAU RADD) ---
            for (Map.Entry<String, Double> entry : porsiFurudh.entrySet()) {
                hasilBagian.put(entry.getKey(), entry.getValue() * totalHarta);
                porsiBagian.put(entry.getKey(), porsiFurudhStr.get(entry.getKey()));
            }

            sisaHarta = totalHarta - hasilBagian.values().stream().mapToDouble(d -> d).sum();
            boolean adaAshabah = false;

            if (sisaHarta > 1) {
                if (adaAnakLaki) {
                    adaAshabah = true;
                    if (porsiFurudh.containsKey("Anak Perempuan")) {
                        sisaHarta += hasilBagian.remove("Anak Perempuan");
                    }
                    int pembagi = (anakLaki * 2) + anakPerempuan;
                    if (pembagi > 0) {
                        hasilBagian.put("Anak Laki-laki", (sisaHarta / pembagi) * 2 * anakLaki);
                        porsiBagian.put("Anak Laki-laki", "Sisa (Ashabah)");
                        if (anakPerempuan > 0) {
                            hasilBagian.put("Anak Perempuan", (sisaHarta / pembagi) * anakPerempuan);
                            porsiBagian.put("Anak Perempuan", "Sisa (Ashabah)");
                        }
                    }
                } else if (adaCucuLaki) {
                    // Cucu laki-laki menjadi Ashabah jika tidak ada anak laki-laki
                    adaAshabah = true;
                    if (porsiFurudh.containsKey("Cucu Perempuan")) {
                        sisaHarta += hasilBagian.remove("Cucu Perempuan");
                    }
                    int pembagi = (cucuLaki * 2) + cucuPerempuan;
                    if (pembagi > 0) {
                        hasilBagian.put("Cucu Laki-laki", (sisaHarta / pembagi) * 2 * cucuLaki);
                        porsiBagian.put("Cucu Laki-laki", "Sisa (Ashabah)");
                        if (cucuPerempuan > 0) {
                            hasilBagian.put("Cucu Perempuan", (sisaHarta / pembagi) * cucuPerempuan);
                            porsiBagian.put("Cucu Perempuan", "Sisa (Ashabah)");
                        }
                    }
                } else if (adaAyah) {
                    adaAshabah = true;
                    hasilBagian.put("Ayah", hasilBagian.getOrDefault("Ayah", 0.0) + sisaHarta);
                    if (porsiBagian.containsKey("Ayah")) {
                        porsiBagian.put("Ayah", porsiBagian.get("Ayah") + " + Sisa");
                    } else {
                        porsiBagian.put("Ayah", "Sisa");
                    }
                } else if (adaKakek && (saudaraLkKandung > 0 || saudaraPrKandung > 0 || saudaraLkSeayah > 0 || saudaraPrSeayah > 0)) {
                    adaAshabah = true;
                    double bagianKakekYgSudahDiterima = hasilBagian.getOrDefault("Kakek", 0.0);
                    double nilaiOpsiSatuPerEnam = totalHarta / 6.0;
                    int totalWeight = 2;
                    if (saudaraLkKandung > 0 || saudaraPrKandung > 0) { totalWeight += saudaraLkKandung * 2 + saudaraPrKandung; } else { totalWeight += saudaraLkSeayah * 2 + saudaraPrSeayah; }
                    double nilaiBagianKakekViaMuqasamah = (sisaHarta / totalWeight) * 2;

                    if (nilaiOpsiSatuPerEnam > (bagianKakekYgSudahDiterima + nilaiBagianKakekViaMuqasamah)) {
                        double tambahanUtkKakek = Math.max(0, nilaiOpsiSatuPerEnam - bagianKakekYgSudahDiterima);
                        hasilBagian.put("Kakek", bagianKakekYgSudahDiterima + tambahanUtkKakek);
                        porsiBagian.put("Kakek", "1/6 (dari Muqasamah)");
                        sisaHarta -= tambahanUtkKakek;
                    } else {
                        hasilBagian.put("Kakek", bagianKakekYgSudahDiterima + nilaiBagianKakekViaMuqasamah);
                        porsiBagian.put("Kakek", porsiBagian.get("Kakek") + " + Sisa (Muqasamah)");
                        sisaHarta -= nilaiBagianKakekViaMuqasamah;
                    }
                    int weightSaudara = totalWeight - 2;
                    if (sisaHarta > 1 && weightSaudara > 0) {
                        if (saudaraLkKandung > 0 || saudaraPrKandung > 0) {
                            if (saudaraLkKandung > 0) hasilBagian.put("Saudara Lk Kandung", sisaHarta * (saudaraLkKandung * 2.0 / weightSaudara));
                            if (saudaraPrKandung > 0) hasilBagian.put("Saudara Pr Kandung", sisaHarta * (saudaraPrKandung * 1.0 / weightSaudara));
                        } else {
                            if (saudaraLkSeayah > 0) hasilBagian.put("Saudara Lk Seayah", sisaHarta * (saudaraLkSeayah * 2.0 / weightSaudara));
                            if (saudaraPrSeayah > 0) hasilBagian.put("Saudara Pr Seayah", sisaHarta * (saudaraPrSeayah * 1.0 / weightSaudara));
                        }
                    }
                } else if (adaKakek) {
                    adaAshabah = true;
                    hasilBagian.put("Kakek", hasilBagian.getOrDefault("Kakek", 0.0) + sisaHarta);
                    if (porsiBagian.containsKey("Kakek")) {
                        porsiBagian.put("Kakek", porsiBagian.get("Kakek") + " + Sisa");
                    } else {
                        porsiBagian.put("Kakek", "Sisa");
                    }
                } else if (saudaraLkKandung > 0 || saudaraPrKandung > 0) { // Ashabah bi al-ghayr (full) must be checked first
                    adaAshabah = true;
                    if (porsiFurudh.containsKey("Saudara Pr Kandung")) {
                        sisaHarta += hasilBagian.remove("Saudara Pr Kandung");
                        porsiBagian.remove("Saudara Pr Kandung");
                    }
                    int pembagi = (saudaraLkKandung * 2) + saudaraPrKandung;
                    if (pembagi > 0) {
                        if (saudaraLkKandung > 0) {
                            hasilBagian.put("Saudara Lk Kandung", (sisaHarta / pembagi) * 2 * saudaraLkKandung);
                            porsiBagian.put("Saudara Lk Kandung", "Sisa (Ashabah bi al-Ghair)");
                        }
                        if (saudaraPrKandung > 0) {
                            hasilBagian.put("Saudara Pr Kandung", (sisaHarta / pembagi) * saudaraPrKandung);
                            porsiBagian.put("Saudara Pr Kandung", "Sisa (Ashabah bi al-Ghair)");
                        }
                    }
                } else if (saudaraLkSeayah > 0 || saudaraPrSeayah > 0) { // Ashabah bi al-ghayr (paternal)
                    adaAshabah = true;
                    if (porsiFurudh.containsKey("Saudara Pr Seayah")) {
                        sisaHarta += hasilBagian.remove("Saudara Pr Seayah");
                        porsiBagian.remove("Saudara Pr Seayah");
                    }
                    int pembagi = (saudaraLkSeayah * 2) + saudaraPrSeayah;
                    if (pembagi > 0) {
                        if (saudaraLkSeayah > 0) {
                            hasilBagian.put("Saudara Lk Seayah", (sisaHarta / pembagi) * 2 * saudaraLkSeayah);
                            porsiBagian.put("Saudara Lk Seayah", "Sisa (Ashabah bi al-Ghair)");
                        }
                        if (saudaraPrSeayah > 0) {
                            hasilBagian.put("Saudara Pr Seayah", (sisaHarta / pembagi) * saudaraPrSeayah);
                            porsiBagian.put("Saudara Pr Seayah", "Sisa (Ashabah bi al-Ghair)");
                        }
                    }
                // --- Kasus Ashabah ma'al Ghair ---
                // Baru cek kasus ini setelah tidak ada ashabah yg lebih kuat (saudara laki-laki)
                } else if ((saudaraPrKandung > 0 || saudaraPrSeayah > 0) && anakPerempuan > 0 && !adaAnakLaki) {
                    adaAshabah = true;
                    if (saudaraPrKandung > 0) {
                        hasilBagian.put("Saudara Pr Kandung", sisaHarta);
                        porsiBagian.put("Saudara Pr Kandung", "Sisa (Ashabah ma'al Ghair)");
                    } else { // saudaraPrSeayah > 0
                        hasilBagian.put("Saudara Pr Seayah", sisaHarta);
                        porsiBagian.put("Saudara Pr Seayah", "Sisa (Ashabah ma'al Ghair)");
                    }
                } else if (paman > 0) {
                    adaAshabah = true;
                    hasilBagian.put("Paman", sisaHarta);
                    porsiBagian.put("Paman", "Sisa (Ashabah)");
                } else if (sepupu > 0) {
                    adaAshabah = true;
                    hasilBagian.put("Sepupu", sisaHarta);
                    porsiBagian.put("Sepupu", "Sisa (Ashabah)");
                }
            }

            sisaHarta = totalHarta - hasilBagian.values().stream().mapToDouble(d -> d).sum();

            // --- JALUR C: KASUS RADD ---
            if (sisaHarta > 1 && !adaAshabah) {
                for(Map.Entry<String, Double> entry : porsiFurudh.entrySet()) {
                    tambahBagianRadd(entry.getKey(), entry.getValue(), porsiRadd);
                }

                if (!porsiRadd.isEmpty()) {
                    output.append("-> Terdapat sisa Rp ").append(formatRupiah.format(sisaHarta)).append(" yang dikembalikan (Radd) kepada ahli waris berhak.\n\n");
                    double totalPorsiRadd = porsiRadd.values().stream().mapToDouble(d -> d).sum();
                    if (totalPorsiRadd > 0) {
                        for (String ahliWaris : porsiRadd.keySet()) {
                            double tambahanRadd = sisaHarta * (porsiRadd.get(ahliWaris) / totalPorsiRadd);
                            hasilBagian.put(ahliWaris, hasilBagian.get(ahliWaris) + tambahanRadd);
                        }
                    }
                }
            }
        }

        // --- LANGKAH 4: FINALISASI & FORMAT OUTPUT ---
        output.append("\n👥 DETAIL PEMBAGIAN AHLI WARIS\n");
        output.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");

        String[] urutanAhliWaris = {
            "Suami", "Istri", "Ayah", "Ibu", "Kakek", "Nenek",
            "Anak Laki-laki", "Anak Perempuan",
            "Cucu Laki-laki", "Cucu Perempuan",
            "Saudara Lk Kandung", "Saudara Pr Kandung",
            "Saudara Lk Seayah", "Saudara Pr Seayah",
            "Saudara Seibu",
            "Paman", "Sepupu"
        };

        int[] jumlahAhliWaris = {
            adaSuami ? 1 : 0, jumlahIstri, adaAyah ? 1 : 0, adaIbu ? 1 : 0, adaKakek ? 1 : 0, adaNenek ? 1 : 0,
            anakLaki, anakPerempuan,
            cucuLaki, cucuPerempuan,
            saudaraLkKandung, saudaraPrKandung,
            saudaraLkSeayah, saudaraPrSeayah,
            saudaraLkSeibu + saudaraPrSeibu,
            paman, sepupu
        };

        int nomorUrut = 1;
        for (int i = 0; i < urutanAhliWaris.length; i++) {
            String nama = urutanAhliWaris[i];
            if (hasilBagian.containsKey(nama)) {
                String porsi = porsiBagian.get(nama);
                if (porsiRadd.containsKey(nama)) {
                    porsi = porsi + " + Sisa Radd";
                }
                appendHeirOutput(output, nomorUrut++, nama, porsi, jumlahAhliWaris[i], hasilBagian.get(nama));
            }
        }

        output.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sisaHarta = totalHarta - hasilBagian.values().stream().mapToDouble(d -> d).sum();
        if (sisaHarta > 1) {
            output.append("🏛️ SISA HARTA\n");
            output.append("   ").append(formatRupiah.format(sisaHarta)).append("\n");
            output.append("   → Baitul Maal (KHI Psl 191)\n");
        } else {
            output.append("✅ SISA HARTA: Habis Dibagi\n");
        }
        output.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

        return output.toString();
    }

    private void appendHeirOutput(StringBuilder output, int number, String heirName, String portion, int count, double totalShare) {
        if (count <= 0 || totalShare < 1) return;

        // Choose emoji based on heir type
        String emoji = getHeirEmoji(heirName);
        
        output.append(emoji).append(" ").append(heirName);
        if (count > 1) {
            output.append(" (×").append(count).append(")");
        }
        output.append("\n");
        
        output.append("   📐 Porsi: ").append(portion).append("\n");
        
        if (count == 1) {
            output.append("   💵 ").append(formatRupiah.format(totalShare)).append("\n");
        } else {
            output.append("   💵 Total: ").append(formatRupiah.format(totalShare)).append("\n");
            output.append("   👤 Masing-masing: ").append(formatRupiah.format(totalShare / count)).append("\n");
        }
        output.append("\n");
    }
    
    private String getHeirEmoji(String heirName) {
        if (heirName.contains("Suami")) return "👨";
        if (heirName.contains("Istri")) return "👩";
        if (heirName.contains("Ayah")) return "👴";
        if (heirName.contains("Ibu")) return "👵";
        if (heirName.contains("Kakek")) return "👴";
        if (heirName.contains("Nenek")) return "👵";
        if (heirName.contains("Anak Laki")) return "👦";
        if (heirName.contains("Anak Perempuan")) return "👧";
        if (heirName.contains("Cucu Laki")) return "👦";
        if (heirName.contains("Cucu Perempuan")) return "👧";
        if (heirName.contains("Saudara Lk")) return "🧑";
        if (heirName.contains("Saudara Pr")) return "👩";
        if (heirName.contains("Paman")) return "👨‍🦳";
        if (heirName.contains("Sepupu")) return "🧑‍🤝‍🧑";
        return "👤";
    }


    /**
     * Metode bantu ini saya gunakan untuk mengidentifikasi ahli waris yang berhak
     * menerima pengembalian sisa harta (Radd).
     * Sesuai aturan, Suami dan Istri tidak termasuk dalam penerima Radd.
     *
     * @param nama Nama ahli waris.
     * @param porsiNumerik Porsi numerik ahli waris.
     * @param porsiRadd Map untuk menyimpan ahli waris yang berhak menerima Radd.
     */
    private void tambahBagianRadd(String nama, double porsiNumerik, Map<String, Double> porsiRadd) {
        // Logika Radd: Suami/Istri tidak dapat Radd.
        if (!nama.equals("Suami") && !nama.equals("Istri")) {
             porsiRadd.put(nama, porsiNumerik);
        }
    }
    
    /**
     * Metode untuk menghitung waris dan mengembalikan objek HasilWaris terstruktur
     * untuk ditampilkan dalam format card-based di UI.
     */
    public HasilWaris hitungStructured(double totalHarta,
                         boolean adaSuami, int jumlahIstri, boolean adaAyah, boolean adaIbu, boolean adaKakek, boolean adaNenek,
                         int anakLaki, int anakPerempuan, int cucuLaki, int cucuPerempuan,
                         int saudaraLkKandung, int saudaraPrKandung,
                         int saudaraLkSeayah, int saudaraPrSeayah,
                         int saudaraLkSeibu, int saudaraPrSeibu,
                         int paman, int sepupu) {
        
        // Call the existing hitung method first to populate hasilBagian and porsiBagian
        hitung(totalHarta, adaSuami, jumlahIstri, adaAyah, adaIbu, adaKakek, adaNenek,
               anakLaki, anakPerempuan, cucuLaki, cucuPerempuan,
               saudaraLkKandung, saudaraPrKandung,
               saudaraLkSeayah, saudaraPrSeayah, saudaraLkSeibu, saudaraPrSeibu,
               paman, sepupu);
        
        // Check for special case
        String kasusKhusus = null;
        boolean isUmariyyatain = adaIbu && adaAyah && (adaSuami || jumlahIstri > 0) &&
                                 anakLaki == 0 && anakPerempuan == 0 && cucuLaki == 0 && cucuPerempuan == 0 &&
                                 saudaraLkKandung == 0 && saudaraPrKandung == 0 &&
                                 saudaraLkSeayah == 0 && saudaraPrSeayah == 0 &&
                                 saudaraLkSeibu == 0 && saudaraPrSeibu == 0 &&
                                 paman == 0 && sepupu == 0;
        if (isUmariyyatain) {
            kasusKhusus = "Umariyyatain (Gharrawain)\nIbu mendapat 1/3 dari sisa setelah bagian suami/istri.";
        }
        
        // Build list of ahli waris
        List<HasilWaris.AhliWarisItem> daftarAhliWaris = new ArrayList<>();
        
        String[] urutanAhliWaris = {
            "Suami", "Istri", "Ayah", "Ibu", "Kakek", "Nenek",
            "Anak Laki-laki", "Anak Perempuan",
            "Cucu Laki-laki", "Cucu Perempuan",
            "Saudara Lk Kandung", "Saudara Pr Kandung",
            "Saudara Lk Seayah", "Saudara Pr Seayah",
            "Saudara Seibu",
            "Paman", "Sepupu"
        };
        
        int[] jumlahAhliWaris = {
            adaSuami ? 1 : 0, jumlahIstri, adaAyah ? 1 : 0, adaIbu ? 1 : 0, adaKakek ? 1 : 0, adaNenek ? 1 : 0,
            anakLaki, anakPerempuan,
            cucuLaki, cucuPerempuan,
            saudaraLkKandung, saudaraPrKandung,
            saudaraLkSeayah, saudaraPrSeayah,
            saudaraLkSeibu + saudaraPrSeibu,
            paman, sepupu
        };
        
        for (int i = 0; i < urutanAhliWaris.length; i++) {
            String nama = urutanAhliWaris[i];
            if (hasilBagian.containsKey(nama)) {
                String porsi = porsiBagian.get(nama);
                String emoji = getHeirEmoji(nama);
                int jumlah = jumlahAhliWaris[i];
                double bagian = hasilBagian.get(nama);
                
                if (jumlah > 0 && bagian >= 1) {
                    daftarAhliWaris.add(new HasilWaris.AhliWarisItem(nama, emoji, porsi, jumlah, bagian));
                }
            }
        }
        
        // Calculate remaining
        double sisaHarta = totalHarta - hasilBagian.values().stream().mapToDouble(d -> d).sum();
        boolean sisaKeBaitulMaal = sisaHarta > 1;
        
        return new HasilWaris(totalHarta, kasusKhusus, daftarAhliWaris, sisaHarta, sisaKeBaitulMaal);
    }
}