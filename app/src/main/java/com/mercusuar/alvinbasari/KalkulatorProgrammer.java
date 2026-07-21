package com.mercusuar.alvinbasari;

import java.util.Locale;

/**
 * Ini adalah kelas logika utama untuk Kalkulator Programmer.
 * Saya merancangnya untuk memiliki dua fungsi utama:
 * 1. Sebagai kelas 'stateful' yang bisa melakukan operasi aritmatika (+, -, *, /)
 *    dengan mengingat keadaan (operand dan operator saat ini).
 * 2. Menyediakan metode 'static' untuk konversi cepat antar basis angka.
 * Pemisahan ini membuat logika kalkulator terpusat di satu tempat dan tidak
 * bergantung pada UI, sehingga lebih mudah dikelola dan diuji.
 */
public class KalkulatorProgrammer {

    /**
     * Enum ini saya buat untuk merepresentasikan sistem bilangan (basis)
     * yang didukung oleh kalkulator. Menggunakan enum membuat kode lebih aman
     * dan mudah dibaca daripada menggunakan string atau integer biasa.
     * Setiap anggota enum menyimpan radix (basis angka) dan nama tampilannya.
     */
    public enum Base {
        HEX(16, "Hex"),
        DEC(10, "Dec"),
        OCT(8, "Oct"),
        BIN(2, "Bin");

        public final int radix;
        public final String name;

        Base(int radix, String name) {
            this.radix = radix;
            this.name = name;
        }
    }

    /**
     * Ini adalah kelas data sederhana (POJO) yang saya gunakan untuk membungkus
     * hasil konversi sebuah angka ke dalam semua empat basis.
     * Ini memudahkan pengiriman data hasil konversi dari satu metode ke metode lain,
     * dan juga menyertakan field untuk pesan error jika konversi gagal.
     */
    public static class HasilKonversi {
        public final String hex;
        public final String dec;
        public final String oct;
        public final String bin;
        public final String errorMessage;

        // Konstruktor utama untuk hasil yang sukses.
        public HasilKonversi(String hex, String dec, String oct, String bin, String errorMessage) {
            this.hex = hex;
            this.dec = dec;
            this.oct = oct;
            this.bin = bin;
            this.errorMessage = errorMessage;
        }

        // Konstruktor yang lebih simpel untuk kasus error.
        public HasilKonversi(String errorMessage) {
            this("", "", "", "", errorMessage);
        }
    }

    /**
     * Metode statis ini saya buat untuk melakukan konversi satu arah.
     * Ia menerima sebuah string angka dan basis asalnya, lalu mengembalikannya
     * dalam bentuk objek HasilKonversi yang berisi representasi di semua basis.
     * Metode ini 'stateless' dan digunakan oleh Activity untuk memperbarui tampilan konversi.
     * @param inputString Angka dalam bentuk string yang akan dikonversi.
     * @param inputBase Basis dari angka yang diinput.
     * @return Objek HasilKonversi.
     */
    public static HasilKonversi konversi(String inputString, Base inputBase) {
        if (inputString == null || inputString.trim().isEmpty()) {
            // Jika input kosong, saya anggap nilainya 0 untuk semua basis.
            return new HasilKonversi("0", "0", "0", "0", null);
        }

        try {
            // Kunci utama konversi: parse string input ke tipe data 'long' menggunakan radix yang sesuai.
            long value = Long.parseUnsignedLong(inputString.trim(), inputBase.radix);

            // Setelah mendapatkan nilai long, konversi ke string untuk setiap basis jadi mudah
            // menggunakan metode bawaan dari kelas Long.
            String hex = Long.toHexString(value).toUpperCase(Locale.ROOT);
            String dec = String.valueOf(value);
            String oct = Long.toOctalString(value);
            String bin = Long.toBinaryString(value);

            // Kembalikan hasil dalam bentuk objek HasilKonversi.
            return new HasilKonversi(hex, dec, oct, bin, null);

        } catch (NumberFormatException e) {
            // Tangani jika input tidak valid untuk basisnya, misal mengetik 'A' di mode DEC.
            return new HasilKonversi("Input tidak valid untuk basis " + inputBase.name + ".");
        } catch (Exception e) {
            // Tangani error umum lainnya.
            return new HasilKonversi("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // --- Variabel Internal untuk Logika Kalkulator Aritmatika ---
    // Variabel-variabel ini menyimpan 'state' atau keadaan dari kalkulator saat digunakan.
    private long currentOperand = 0; // Angka yang sedang diketik atau hasil dari operasi terakhir.
    private long previousOperand = 0; // Angka yang disimpan setelah operator ditekan.
    private char pendingOperator = ' '; // Operator (+, -, *, /) yang sedang menunggu operand kedua.
    private boolean newNumberStarted = true; // Flag untuk menandai apakah input angka baru telah dimulai.
    private Base currentBase = Base.DEC; // Basis angka yang sedang aktif, default-nya Desimal.
    private String currentInputString = "0"; // Representasi string dari angka yang sedang diketik.
    private String fullExpressionString = "0"; // Representasi string dari seluruh ekspresi yang tampil di layar utama.

    public KalkulatorProgrammer() {
        // Konstruktor ini memanggil clear() untuk memastikan kalkulator
        // dimulai dari keadaan bersih (nilai 0).
        clear();
    }

    /**
     * Metode ini saya gunakan untuk mereset kalkulator ke keadaan awal.
     * Semua operand, operator, dan string tampilan diatur ulang ke nilai default.
     */
    public void clear() {
        currentOperand = 0;
        previousOperand = 0;
        pendingOperator = ' ';
        newNumberStarted = true;
        currentInputString = "0";
        fullExpressionString = "0";
    }

    /**
     * Metode ini dipanggil saat pengguna mengganti basis angka (misal dari DEC ke HEX).
     * Ia akan mengubah basis internal dan memperbarui string tampilan agar
     * merefleksikan angka saat ini dalam basis yang baru.
     * @param base Basis baru yang dipilih pengguna.
     */
    public void setCurrentBase(Base base) {
        try {
            long val = currentOperand; // Ambil nilai numerik saat ini.
            this.currentBase = base; // Set basis internal.
            // Ubah nilai numerik ke string dengan basis baru.
            currentInputString = Long.toUnsignedString(val, currentBase.radix).toUpperCase(Locale.ROOT);
            // Bangun ulang string ekspresi lengkap sesuai keadaan saat ini.
            if (pendingOperator == ' ') {
                fullExpressionString = currentInputString;
            } else {
                fullExpressionString = Long.toUnsignedString(previousOperand, currentBase.radix).toUpperCase(Locale.ROOT) + pendingOperator + currentInputString;
            }
        } catch (NumberFormatException e) {
            // Tangani jika terjadi error saat konversi.
            currentInputString = "ERROR";
            fullExpressionString = "ERROR";
        }
    }

    /**
     * Getter sederhana untuk mendapatkan basis yang sedang aktif.
     */
    public Base getCurrentBase() {
        return currentBase;
    }

    /**
     * Metode ini dipanggil setiap kali pengguna menekan tombol digit (0-9, A-F).
     * Logika di dalamnya menangani penambahan digit ke angka yang sedang diketik.
     * @param digit String dari tombol yang ditekan.
     */
    public void appendDigit(String digit) {
        // Jika ini adalah digit pertama dari angka baru (setelah operator atau clear),
        // maka ganti string saat ini dengan digit baru.
        if (newNumberStarted) {
            currentInputString = digit;
            if (pendingOperator == ' ') {
                fullExpressionString = digit;
            } else {
                fullExpressionString = Long.toUnsignedString(previousOperand, currentBase.radix).toUpperCase(Locale.ROOT) + pendingOperator + digit;
            }
            newNumberStarted = false;
        } else {
            // Jika bukan, tambahkan digit ke akhir string yang ada.
            if (currentInputString.equals("0") && !digit.equals("0")) {
                currentInputString = digit;
            } else {
                currentInputString += digit;
            }

            // Perbarui string ekspresi lengkap.
            if (pendingOperator == ' ') {
                fullExpressionString = currentInputString;
            } else {
                int lastOperatorIndex = fullExpressionString.lastIndexOf(pendingOperator);
                if (lastOperatorIndex != -1) {
                    fullExpressionString = fullExpressionString.substring(0, lastOperatorIndex + 1) + currentInputString;
                }
            }
        }

        try {
            // Setelah string diperbarui, parse kembali ke nilai numerik (long).
            currentOperand = Long.parseUnsignedLong(currentInputString, currentBase.radix);
        } catch (NumberFormatException e) {
            // Jika terjadi error (misal, overflow), batalkan penambahan digit terakhir.
            currentInputString = currentInputString.substring(0, currentInputString.length() - digit.length());
            if (currentInputString.isEmpty()) currentInputString = "0";

            if (pendingOperator == ' ') {
                fullExpressionString = currentInputString;
            } else {
                int lastOperatorIndex = fullExpressionString.lastIndexOf(pendingOperator);
                if (lastOperatorIndex != -1) {
                    fullExpressionString = fullExpressionString.substring(0, lastOperatorIndex + 1) + currentInputString;
                }
            }
        }
    }

    /**
     * Metode ini dipanggil saat pengguna menekan tombol operator (+, -, *, /).
     * Ia akan menyimpan operand saat ini dan operator yang ditekan.
     * @param operator Karakter dari tombol operator yang ditekan.
     */
    public void setOperator(char operator) {
        // Jika pengguna menekan operator beruntun (misal: 12 + 3 -), hitung dulu hasil "12 + 3".
        if (pendingOperator != ' ' && !newNumberStarted) {
            calculate();
        }
        previousOperand = currentOperand; // Simpan angka saat ini sebagai operand sebelumnya.
        pendingOperator = operator; // Simpan operator yang ditekan.
        newNumberStarted = true; // Set flag bahwa input selanjutnya adalah angka baru.
        // Perbarui tampilan ekspresi.
        fullExpressionString = Long.toUnsignedString(previousOperand, currentBase.radix).toUpperCase(Locale.ROOT) + operator;
        currentInputString = "0";
    }

    /**
     * Metode ini dipanggil saat pengguna menekan tombol "=".
     * Ia akan melakukan perhitungan menggunakan operand dan operator yang tersimpan.
     */
    public void calculate() {
        if (pendingOperator == ' ' || newNumberStarted) {
            // Jika tidak ada operator yang menunggu, tidak ada yang perlu dihitung.
            fullExpressionString = currentInputString;
            return;
        }

        try {
            // Lakukan operasi aritmatika yang sesuai.
            switch (pendingOperator) {
                case '+':
                    currentOperand = previousOperand + currentOperand;
                    break;
                case '-':
                case '−': // Support minus sign
                    currentOperand = previousOperand - currentOperand;
                    break;
                case '*':
                case '×': // Support multiplication sign
                    currentOperand = previousOperand * currentOperand;
                    break;
                case '/':
                case '÷': // Support division sign
                    if (currentOperand == 0) {
                        // Tangani kasus pembagian dengan nol.
                        fullExpressionString = "Error: Div by 0";
                        currentInputString = "0";
                        currentOperand = 0;
                        pendingOperator = ' ';
                        newNumberStarted = true;
                        return;
                    } else {
                        currentOperand = previousOperand / currentOperand;
                    }
                    break;
            }
            // Setelah dihitung, hasilnya menjadi operand saat ini.
            currentInputString = Long.toUnsignedString(currentOperand, currentBase.radix).toUpperCase(Locale.ROOT);
            fullExpressionString = currentInputString; // Tampilan utama menunjukkan hasil.
            pendingOperator = ' '; // Reset operator.
            newNumberStarted = true;
        } catch (Exception e) {
            // Tangani error umum saat kalkulasi.
            fullExpressionString = "Error";
            currentInputString = "0";
            currentOperand = 0;
            pendingOperator = ' ';
            newNumberStarted = true;
        }
    }

    /**
     * Getter untuk mendapatkan nilai numerik saat ini.
     * Berguna untuk Activity saat ingin mengonversi nilai.
     */
    public long getCurrentValue() {
        return currentOperand;
    }

    /**
     * Getter untuk mendapatkan string yang akan ditampilkan di layar utama kalkulator.
     */
    public String getDisplayString() {
        return fullExpressionString;
    }

    /**
     * Metode untuk menangani logika tombol backspace/hapus.
     */
    public void backspace() {
        if (fullExpressionString.equals("0") || fullExpressionString.contains("Error")) {
            return; // Tidak melakukan apa-apa jika tampilan sudah 0 atau error.
        }

        // Jika pengguna baru saja menekan operator, backspace akan menghapus operator tersebut.
        if (newNumberStarted && pendingOperator != ' ') {
            fullExpressionString = Long.toString(previousOperand, currentBase.radix).toUpperCase(Locale.ROOT);
            currentInputString = fullExpressionString;
            currentOperand = previousOperand;
            pendingOperator = ' ';
            newNumberStarted = false;
        } else if (currentInputString.length() > 1) {
            // Jika angka memiliki lebih dari satu digit, hapus digit terakhir.
            currentInputString = currentInputString.substring(0, currentInputString.length() - 1);
            try {
                currentOperand = Long.parseLong(currentInputString, currentBase.radix);
            } catch (NumberFormatException e) {
                currentOperand = 0;
            }
            // Perbarui tampilan ekspresi.
            if (pendingOperator == ' ') {
                fullExpressionString = currentInputString;
            } else {
                int lastOperatorIndex = fullExpressionString.lastIndexOf(pendingOperator);
                if (lastOperatorIndex != -1) {
                    fullExpressionString = fullExpressionString.substring(0, lastOperatorIndex + 1) + currentInputString;
                }
            }
        } else {
            // Jika hanya ada satu digit, reset ke 0.
            currentInputString = "0";
            currentOperand = 0;
            if (pendingOperator == ' ') {
                fullExpressionString = "0";
            } else {
                int lastOperatorIndex = fullExpressionString.lastIndexOf(pendingOperator);
                if (lastOperatorIndex != -1) {
                    fullExpressionString = fullExpressionString.substring(0, lastOperatorIndex + 1) + "0";
                }
            }
            newNumberStarted = true;
        }
    }


}