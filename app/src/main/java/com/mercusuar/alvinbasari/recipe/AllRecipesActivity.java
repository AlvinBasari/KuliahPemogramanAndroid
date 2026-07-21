package com.mercusuar.alvinbasari.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.RecipeAdapter;
import com.mercusuar.alvinbasari.RecipeDetailActivity;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity untuk menampilkan semua resep yang sudah disetujui
 */
public class AllRecipesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textEmpty;

    private RecipeAdapter adapter;
    private List<RecipeResponse.Recipe> recipeList;
    private RecipeApiService recipeApiService;

    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_recipes);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        recipeApiService = RetrofitClient.getRecipeApiService();

        setupViews();
        setupRecyclerView();
        
        // Check for query intent (e.g. from category click)
        if (getIntent().hasExtra("EXTRA_QUERY")) {
            currentQuery = getIntent().getStringExtra("EXTRA_QUERY");
            
            // Update Title based on Category
            TextView tvTitle = findViewById(R.id.tvPageTitle);
            TextView tvSubtitle = findViewById(R.id.tvPageSubtitle);
            
            if (tvTitle != null) {
                tvTitle.setText("Semua " + currentQuery);
            }
            if (tvSubtitle != null) {
                tvSubtitle.setText("Aneka resep " + currentQuery + " pilihan");
            }
        }

        loadRecipes(currentPage);
        setupScrollListener();
    }



    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewRecipes);
        progressBar = findViewById(R.id.progressBar);
        textEmpty = findViewById(R.id.textEmpty);
        
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        recipeList = new ArrayList<>();
        adapter = new RecipeAdapter(this, recipeList);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);
    }

    private void setupScrollListener() {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@androidx.annotation.NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                androidx.recyclerview.widget.GridLayoutManager layoutManager = (androidx.recyclerview.widget.GridLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                                && firstVisibleItemPosition >= 0
                                && totalItemCount >= 10) { // Load next page
                            currentPage++;
                            loadRecipes(currentPage);
                        }
                    }
                }
            }
        });
    }

    private void loadRecipes(final int page) {
        isLoading = true;
        if (page == 1) {
            progressBar.setVisibility(View.VISIBLE);
            textEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
        }

        recipeApiService.searchRecipes(currentQuery, page).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                isLoading = false;
                if (page == 1) progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeResponse.Recipe> incomingRecipes = response.body().getMeals();
                    
                    if (incomingRecipes != null && !incomingRecipes.isEmpty()) {
                        if (page == 1) {
                            recipeList.clear();
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                        recipeList.addAll(incomingRecipes);
                        adapter.notifyDataSetChanged();
                    } else {
                        isLastPage = true;
                        if (page == 1) {
                            textEmpty.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    }
                } else {
                    if (page == 1) {
                        textEmpty.setText("Gagal memuat resep");
                        textEmpty.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                isLoading = false;
                if (page == 1) {
                    progressBar.setVisibility(View.GONE);
                    textEmpty.setText("Error: " + t.getMessage());
                    textEmpty.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}
