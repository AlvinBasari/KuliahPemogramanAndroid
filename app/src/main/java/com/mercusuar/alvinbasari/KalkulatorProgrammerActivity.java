package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

/**
 * Ini adalah kelas Activity utama untuk antarmuka pengguna (UI) Kalkulator Programmer.
 * Saya merancang kelas ini untuk menjadi jembatan antara pengguna dan logika perhitungan
 * yang ada di kelas `KalkulatorProgrammer`. Tugas utamanya meliputi:
 * 1. Menginisialisasi semua komponen UI (tombol, display teks).
 * 2. Mendaftarkan listener untuk menangani interaksi pengguna (klik tombol).
 * 3. Memperbarui tampilan kalkulator berdasarkan status dari kelas logika.
 * 4. Mengelola status aktif/non-aktif tombol keypad sesuai dengan basis yang dipilih.
 */
public class KalkulatorProgrammerActivity extends AppCompatActivity {

        // Objek dari kelas logika KalkulatorProgrammer yang akan menangani semua perhitungan.
        private KalkulatorProgrammer calculator;

        // Komponen TextView untuk menampilkan input/hasil utama dan konversi di berbagai basis.
        private TextView currentInputDisplay, displayHex, displayDec, displayOct, displayBin;

        // RadioGroup untuk memilih basis angka (HEX, DEC, OCT, BIN).
        private RadioGroup radioGroupBaseSelection;

        // Map untuk menyimpan referensi ke semua tombol digit (0-9, A-F) agar mudah diakses.
        private Map<Integer, Button> digitButtons;

        // Tombol-tombol operasi dan kontrol kalkulator.
        private Button buttonClear, buttonEquals, buttonDivide, buttonMultiply, buttonSubtract, buttonAdd, buttonBackspace;

    
        /**
         * Metode ini adalah titik masuk utama (entry point) saat Activity ini dibuat.
         * Saya menginisialisasi semua yang diperlukan di sini.
         */
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            // Menghubungkan Activity ini dengan layout XML yang sudah saya desain.
            setContentView(R.layout.activity_kalkulator_programmer);

            // Membuat instance dari kelas logika kalkulator.
            calculator = new KalkulatorProgrammer();

            // Memanggil metode helper untuk menginisialisasi komponen UI.
            setupViews();
            // Memanggil metode helper untuk mendaftarkan listener pada tombol-tombol.
            setupListeners();
            // Memperbarui tampilan awal kalkulator.
            updateDisplay();
            // Mengatur status aktif/non-aktif tombol keypad sesuai basis default.
            updateKeypadEnabledState();
        }

    

        /**
         * Metode ini saya gunakan untuk menginisialisasi semua komponen UI
         * dengan mencari ID yang sesuai dari layout XML.
         */
        private void setupViews() {
            currentInputDisplay = findViewById(R.id.currentInputDisplay);
            displayHex = findViewById(R.id.displayHex);
            displayDec = findViewById(R.id.displayDec);
            displayOct = findViewById(R.id.displayOct);
            displayBin = findViewById(R.id.displayBin);
            radioGroupBaseSelection = findViewById(R.id.radioGroupBaseSelection);

            // Menginisialisasi semua tombol digit dan huruf (0-9, A-F) dan menyimpannya di Map.
            // Ini memudahkan saya untuk mengelola status aktif/non-aktif tombol nanti.
            digitButtons = new HashMap<>();
            digitButtons.put(R.id.button0, findViewById(R.id.button0));
            digitButtons.put(R.id.button1, findViewById(R.id.button1));
            digitButtons.put(R.id.button2, findViewById(R.id.button2));
            digitButtons.put(R.id.button3, findViewById(R.id.button3));
            digitButtons.put(R.id.button4, findViewById(R.id.button4));
            digitButtons.put(R.id.button5, findViewById(R.id.button5));
            digitButtons.put(R.id.button6, findViewById(R.id.button6));
            digitButtons.put(R.id.button7, findViewById(R.id.button7));
            digitButtons.put(R.id.button8, findViewById(R.id.button8));
            digitButtons.put(R.id.button9, findViewById(R.id.button9));
            digitButtons.put(R.id.buttonA, findViewById(R.id.buttonA));
            digitButtons.put(R.id.buttonB, findViewById(R.id.buttonB));
            digitButtons.put(R.id.buttonC, findViewById(R.id.buttonC));
            digitButtons.put(R.id.buttonD, findViewById(R.id.buttonD));
            digitButtons.put(R.id.buttonE, findViewById(R.id.buttonE));
            digitButtons.put(R.id.buttonF, findViewById(R.id.buttonF));

            // Menginisialisasi tombol-tombol operasi dan kontrol.
            buttonClear = findViewById(R.id.buttonClear);
            buttonEquals = findViewById(R.id.buttonEquals);
            buttonDivide = findViewById(R.id.buttonDivide);
            buttonMultiply = findViewById(R.id.buttonMultiply);
            buttonSubtract = findViewById(R.id.buttonSubtract);
            buttonAdd = findViewById(R.id.buttonAdd);
            buttonBackspace = findViewById(R.id.buttonBackspace);
        }

        /**
         * Metode ini saya gunakan untuk mendaftarkan semua listener (pendengar event)
         * untuk tombol-tombol dan RadioGroup. Ini memisahkan logika inisialisasi UI
         * dari logika penanganan event.
         */
        private void setupListeners() {
            // Mendaftarkan listener untuk tombol digit dan huruf heksadesimal.
            // Saya menggunakan loop untuk menghindari duplikasi kode.
            for (Map.Entry<Integer, Button> entry : digitButtons.entrySet()) {
                entry.getValue().setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onDigitClick(v);
                    }
                });
            }

            // Mendaftarkan listener untuk tombol operator.
            buttonDivide.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onOperatorClick(v);
                }
            });
            buttonMultiply.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onOperatorClick(v);
                }
            });
            buttonSubtract.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onOperatorClick(v);
                }
            });
            buttonAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onOperatorClick(v);
                }
            });

            // Mendaftarkan listener untuk tombol Clear, Equals, dan Backspace.
            buttonClear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onClearClick(v);
                }
            });
            buttonEquals.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onEqualsClick(v);
                }
            });
            buttonBackspace.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackspaceClick(v);
                }
            });

            // Mendaftarkan listener untuk RadioGroup pemilihan basis.
            radioGroupBaseSelection.setOnCheckedChangeListener((group, checkedId) -> {
                KalkulatorProgrammer.Base newBase;
                // Menentukan basis baru berdasarkan tombol radio yang dipilih.
                if (checkedId == R.id.radioHex) {
                    newBase = KalkulatorProgrammer.Base.HEX;
                } else if (checkedId == R.id.radioDec) {
                    newBase = KalkulatorProgrammer.Base.DEC;
                } else if (checkedId == R.id.radioOct) {
                    newBase = KalkulatorProgrammer.Base.OCT;
                } else { // R.id.radioBin
                    newBase = KalkulatorProgrammer.Base.BIN;
                }
                // Memberi tahu kelas logika untuk mengubah basis.
                calculator.setCurrentBase(newBase);
                // Memperbarui status tombol keypad dan tampilan.
                updateKeypadEnabledState();
                updateDisplay();
            });
        }

    

        /**
         * Handler untuk event klik tombol digit (0-9, A-F).
         * @param v View (tombol) yang diklik.
         */
        private void onDigitClick(View v) {
            Button b = (Button) v;
            // Memberi tahu kelas logika untuk menambahkan digit.
            calculator.appendDigit(b.getText().toString());
            // Memperbarui semua tampilan.
            updateDisplay();
        }

        /**
         * Handler untuk event klik tombol operator (+, -, *, /).
         * @param v View (tombol) yang diklik.
         */
        private void onOperatorClick(View v) {
            Button b = (Button) v;
            // Memberi tahu kelas logika untuk mengatur operator.
            calculator.setOperator(b.getText().charAt(0));
            // Memperbarui semua tampilan.
            updateDisplay();
        }

        /**
         * Handler untuk event klik tombol Clear (C).
         * @param v View (tombol) yang diklik.
         */
        private void onClearClick(View v) {
            // Memberi tahu kelas logika untuk mereset kalkulator.
            calculator.clear();
            // Memperbarui semua tampilan.
            updateDisplay();
        }

        /**
         * Handler untuk event klik tombol Equals (=).
         * @param v View (tombol) yang diklik.
         */
        private void onEqualsClick(View v) {
            // Memberi tahu kelas logika untuk melakukan perhitungan.
            calculator.calculate();
            // Memperbarui semua tampilan.
            updateDisplay();
        }

        /**
         * Handler untuk event klik tombol Backspace (DEL).
         * @param v View (tombol) yang diklik.
         */
        private void onBackspaceClick(View v) {
            // Memberi tahu kelas logika untuk menghapus karakter terakhir.
            calculator.backspace();
            // Memperbarui semua tampilan.
            updateDisplay();
        }

        /**
         * Metode ini saya gunakan untuk memperbarui semua TextView di UI
         * agar merefleksikan status kalkulator saat ini.
         * Ini termasuk tampilan input/ekspresi utama dan konversi ke semua basis.
         */
        private void updateDisplay() {
            long currentValue = calculator.getCurrentValue();
            KalkulatorProgrammer.Base currentBase = calculator.getCurrentBase();

            // Memperbarui tampilan utama (input/ekspresi).
            currentInputDisplay.setText(calculator.getDisplayString());

            // Menggunakan metode konversi statis dari kelas logika untuk mendapatkan
            // representasi angka di semua basis.
            KalkulatorProgrammer.HasilKonversi hasil = KalkulatorProgrammer.konversi(
                    Long.toString(currentValue, currentBase.radix), currentBase);

            // Menampilkan hasil konversi atau pesan error jika ada.
            if (hasil.errorMessage != null) {
                Toast.makeText(this, hasil.errorMessage, Toast.LENGTH_SHORT).show();
                displayHex.setText("ERROR");
                displayDec.setText("ERROR");
                displayOct.setText("ERROR");
                displayBin.setText("ERROR");
            } else {
                displayHex.setText(hasil.hex);
                displayDec.setText(hasil.dec);
                displayOct.setText(hasil.oct);
                displayBin.setText(hasil.bin);
            }
        }

        /**
         * Metode ini saya gunakan untuk mengaktifkan atau menonaktifkan tombol-tombol
         * digit pada keypad sesuai dengan basis angka yang sedang dipilih.
         * Tujuannya adalah untuk mencegah pengguna memasukkan digit yang tidak valid
         * untuk basis tertentu (misal 'A' di mode Desimal).
         */
        private void updateKeypadEnabledState() {
            KalkulatorProgrammer.Base currentBase = calculator.getCurrentBase();
            int radix = currentBase.radix;

            // Iterasi melalui semua tombol digit.
            for (Map.Entry<Integer, Button> entry : digitButtons.entrySet()) {
                Button button = entry.getValue();
                String digitText = button.getText().toString();
                try {
                    // Mencoba mem-parse teks tombol sebagai digit dalam basis saat ini.
                    // Jika berhasil, tombol diaktifkan.
                    Long.parseLong(digitText, radix);
                    button.setEnabled(true);
                } catch (NumberFormatException e) {
                    // Jika gagal (digit tidak valid untuk basis), tombol dinonaktifkan.
                    button.setEnabled(false);
                }
            }
        }

    }
