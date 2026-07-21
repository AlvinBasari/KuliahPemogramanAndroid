package com.mercusuar.alvinbasari.recipe;

import android.content.Context;
import com.mercusuar.alvinbasari.util.SessionManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.RecipeAdapter;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity untuk menampilkan resep favorit yang disimpan di server
 */
public class FavoriteRecipesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textEmpty;

    private RecipeAdapter adapter;
    private List<RecipeResponse.Recipe> favoriteList;

    private RecipeApiService recipeApiService;
    private String authToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_recipes);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get auth token using SessionManager
        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getAuthToken();
        authToken = (token != null) ? "Bearer " + token : "";

        recipeApiService = RetrofitClient.getRecipeApiService();

        setupViews();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }



    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewFavorites);
        progressBar = findViewById(R.id.progressBar);
        textEmpty = findViewById(R.id.textEmpty);
        
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        favoriteList = new ArrayList<>();
        adapter = new RecipeAdapter(this, favoriteList);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);
    }

    private void loadFavorites() {
        progressBar.setVisibility(View.VISIBLE);
        textEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        recipeApiService.getFavorites(authToken).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeResponse.Recipe> recipes = response.body().getMeals();
                    
                    if (recipes == null || recipes.isEmpty()) {
                        textEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        textEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        favoriteList.clear();
                        favoriteList.addAll(recipes);
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    textEmpty.setText("Gagal memuat favorit");
                    textEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                textEmpty.setText("Error: " + t.getMessage());
                textEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    /**
     * Static method untuk menambah resep ke favorit via API
     */
    public static void addToFavorites(Context context, int recipeId) {
        SessionManager sessionManager = new SessionManager(context);
        String authToken = sessionManager.getAuthToken();
        String token = (authToken != null) ? "Bearer " + authToken : "";

        RetrofitClient.getRecipeApiService().addToFavorite(token, recipeId)
            .enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(context, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Gagal menambahkan favorit", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    /**
     * Static method untuk menghapus resep dari favorit via API
     */
    public static void removeFromFavorites(Context context, int recipeId) {
        SessionManager sessionManager = new SessionManager(context);
        String authToken = sessionManager.getAuthToken();
        String token = (authToken != null) ? "Bearer " + authToken : "";

        RetrofitClient.getRecipeApiService().removeFromFavorite(token, recipeId)
            .enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(context, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Gagal menghapus favorit", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
}

