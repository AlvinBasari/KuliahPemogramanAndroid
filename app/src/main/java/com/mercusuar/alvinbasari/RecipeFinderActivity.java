package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.recipe.RecipeResponse;
import com.mercusuar.alvinbasari.recipe.SubmitRecipeActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity utama untuk fitur Pencari Resep Makanan.
 * Menggunakan Retrofit untuk mengambil data dari server sendiri.
 * User juga dapat mengajukan resep baru melalui FAB.
 */
public class RecipeFinderActivity extends AppCompatActivity {

    private EditText editSearchQuery;
    private android.widget.ImageView btnSearchRecipe;
    private ProgressBar progressBar;
    private TextView textErrorMessage;
    private RecyclerView recyclerViewRecipes;
    private FloatingActionButton fabSubmitRecipe;

    private RecipeAdapter recipeAdapter;
    private List<RecipeResponse.Recipe> recipeList;

    private RecipeApiService recipeApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_finder);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize API service
        recipeApiService = RetrofitClient.getRecipeApiService();

        setupViews();
        setupListeners();
        setupRecyclerView();
    }



    private void setupViews() {
        editSearchQuery = findViewById(R.id.editSearchQuery);
        btnSearchRecipe = findViewById(R.id.btnSearchRecipe);
        progressBar = findViewById(R.id.progressBar);
        textErrorMessage = findViewById(R.id.textErrorMessage);
        recyclerViewRecipes = findViewById(R.id.recyclerViewRecipes);
        fabSubmitRecipe = findViewById(R.id.fabSubmitRecipe);
    }

    private void setupListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
        
        btnSearchRecipe.setOnClickListener(v -> {
            String query = editSearchQuery.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(RecipeFinderActivity.this, "Masukkan nama makanan untuk dicari", Toast.LENGTH_SHORT).show();
            } else {
                searchRecipes(query);
            }
        });

        // FAB untuk submit resep baru
        if (fabSubmitRecipe != null) {
            fabSubmitRecipe.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeFinderActivity.this, SubmitRecipeActivity.class);
                startActivity(intent);
            });
        }
    }

    private void setupRecyclerView() {
        recipeList = new ArrayList<>();
        recipeAdapter = new RecipeAdapter(this, recipeList);
        // Use GridLayoutManager with 2 columns
        recyclerViewRecipes.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));
        recyclerViewRecipes.setAdapter(recipeAdapter);
    }

    /**
     * Mencari resep menggunakan Retrofit API
     * @param query Nama makanan yang dicari
     */
    private void searchRecipes(final String query) {
        // Show loading state
        progressBar.setVisibility(View.VISIBLE);
        textErrorMessage.setVisibility(View.GONE);
        recipeList.clear();
        recipeAdapter.notifyDataSetChanged();

        // Make API call using Retrofit
        recipeApiService.searchRecipes(query, 1).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeResponse.Recipe> results = response.body().getMeals();
                    
                    if (results != null && !results.isEmpty()) {
                        // Update header/status for "Found X results"
                        textErrorMessage.setText("Found " + results.size() + " results");
                        textErrorMessage.setTextColor(getResources().getColor(android.R.color.black));
                        textErrorMessage.setVisibility(View.VISIBLE);
                        
                        recipeList.addAll(results);
                        recipeAdapter.notifyDataSetChanged();
                    } else {
                        textErrorMessage.setText("Resep tidak ditemukan untuk pencarian ini.");
                        textErrorMessage.setTextColor(getResources().getColor(R.color.colorSoftRed));
                        textErrorMessage.setVisibility(View.VISIBLE);
                    }
                } else {
                    textErrorMessage.setText("Gagal mengambil data resep. Coba lagi.");
                    textErrorMessage.setTextColor(getResources().getColor(R.color.colorSoftRed));
                    textErrorMessage.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                textErrorMessage.setText("Koneksi internet bermasalah atau server tidak dapat dihubungi. Silakan coba lagi.");
                textErrorMessage.setVisibility(View.VISIBLE);
            }
        });
    }
}

