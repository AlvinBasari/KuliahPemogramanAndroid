package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ini adalah kelas Activity utama untuk fitur Pencari Resep Makanan.
 * Saya merancang kelas ini untuk menangani semua interaksi pengguna di layar pencarian,
 * termasuk mengelola input, memicu proses pencarian di latar belakang menggunakan ExecutorService,
 * dan menampilkan hasilnya dalam sebuah RecyclerView.
 */
public class RecipeFinderActivity extends AppCompatActivity {

    // --- DEKLARASI VARIABEL UNTUK KOMPONEN UI & DATA ---

    private EditText editSearchQuery;
    private Button btnSearchRecipe;
    private ProgressBar progressBar;
    private TextView textErrorMessage;
    private RecyclerView recyclerViewRecipes;

    private RecipeAdapter recipeAdapter;
    private List<RecipeFinder.Recipe> recipeList;

    // Executor untuk menjalankan tugas di background thread.
    private ExecutorService executor;
    // Handler untuk mem-posting hasil kembali ke main thread.
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_finder);

        // Inisialisasi Executor dan Handler
        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());

        setupViews();
        setupListeners();
        setupRecyclerView();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Pastikan untuk mematikan executor saat activity dihancurkan.
        if (executor != null) {
            executor.shutdown();
        }
    }

    private void setupViews() {
        editSearchQuery = findViewById(R.id.editSearchQuery);
        btnSearchRecipe = findViewById(R.id.btnSearchRecipe);
        progressBar = findViewById(R.id.progressBar);
        textErrorMessage = findViewById(R.id.textErrorMessage);
        recyclerViewRecipes = findViewById(R.id.recyclerViewRecipes);
    }

    private void setupListeners() {
        btnSearchRecipe.setOnClickListener(v -> {
            String query = editSearchQuery.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(RecipeFinderActivity.this, "Masukkan nama makanan untuk dicari", Toast.LENGTH_SHORT).show();
            } else {
                // Memulai pencarian resep menggunakan Executor.
                searchRecipes(query);
            }
        });
    }

    private void setupRecyclerView() {
        recipeList = new ArrayList<>();
        recipeAdapter = new RecipeAdapter(this, recipeList);
        recyclerViewRecipes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecipes.setAdapter(recipeAdapter);
    }

    /**
     * Metode untuk melakukan pencarian resep di background thread
     * dan menampilkan hasilnya di UI thread.
     * @param query Nama makanan yang dicari.
     */
    private void searchRecipes(final String query) {
        // Menampilkan progress bar dan membersihkan hasil lama (UI operation).
        progressBar.setVisibility(View.VISIBLE);
        textErrorMessage.setVisibility(View.GONE);
        recipeList.clear();
        recipeAdapter.notifyDataSetChanged();

        // Menjalankan network call di background thread.
        executor.execute(() -> {
            String errorMessage = null;
            List<RecipeFinder.Recipe> result = null;

            try {
                // Memanggil metode dari kelas RecipeFinder untuk melakukan pencarian.
                result = RecipeFinder.searchRecipes(query);
            } catch (Exception e) {
                // Jika terjadi error, simpan pesan errornya.
                errorMessage = e.getMessage();
            }

            final List<RecipeFinder.Recipe> finalResult = result;
            final String finalErrorMessage = errorMessage;

            // Mem-posting hasil kembali ke main thread untuk update UI.
            handler.post(() -> {
                progressBar.setVisibility(View.GONE);

                if (finalErrorMessage != null) {
                    textErrorMessage.setText("Error: " + finalErrorMessage);
                    textErrorMessage.setVisibility(View.VISIBLE);
                } else if (finalResult != null && !finalResult.isEmpty()) {
                    recipeList.addAll(finalResult);
                    recipeAdapter.notifyDataSetChanged();
                } else {
                    textErrorMessage.setText("Resep tidak ditemukan untuk pencarian ini.");
                    textErrorMessage.setVisibility(View.VISIBLE);
                }
            });
        });
    }
}
