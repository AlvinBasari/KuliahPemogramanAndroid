package com.mercusuar.alvinbasari.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.RecipeFinderActivity;
import com.mercusuar.alvinbasari.RecipeDetailActivity;
import com.mercusuar.alvinbasari.adapters.RecipeCardAdapter;
import com.mercusuar.alvinbasari.models.Recipe;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.util.SessionManager;
import com.mercusuar.alvinbasari.recipe.FavoriteResponse;
import com.mercusuar.alvinbasari.model.Category;
import com.mercusuar.alvinbasari.model.CategoriesResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity menu utama untuk fitur resep
 * Menampilkan opsi: Cari Resep, Lihat Semua, Ajukan Resep, Favorit, dan Pengajuan Saya
 */
public class RecipeMenuActivity extends AppCompatActivity implements RecipeCardAdapter.OnRecipeClickListener {

    private LinearLayout navHome;
    private LinearLayout navSearch;
    private LinearLayout navAdd;
    private LinearLayout navFavorite;
    private LinearLayout navProfile;
    // Removed scroll buttons
    private LinearLayout linearLayoutCategories;
    private TextView tvGreeting;
    private RecyclerView rvFeaturedRecipes;
    
    private RecipeCardAdapter adapter;
    private List<Recipe> recipeList;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_menu);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Menu Resep");
        }

        sessionManager = new SessionManager(this);

        setupViews();
        setupListeners();
        setupFeaturedRecipes();
        // Removed setupScrollButtons();
        
        // Load data from API
        loadFeaturedRecipes();
        loadCategories();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        navHome = findViewById(R.id.navHome);
        navSearch = findViewById(R.id.navSearch);
        navAdd = findViewById(R.id.navAdd);
        navFavorite = findViewById(R.id.navFavorite);
        navProfile = findViewById(R.id.navProfile);
        // Removed scroll buttons findViewById
        linearLayoutCategories = findViewById(R.id.linearLayoutCategories);
        rvFeaturedRecipes = findViewById(R.id.rvFeaturedRecipes);
        
        String userName = sessionManager.getUserName();
        if (userName != null && !userName.isEmpty()) {
            tvGreeting.setText("Hi, " + userName);
        } else {
            tvGreeting.setText("Hi, User");
        }
    }

    // Removed setupScrollButtons method

    private void setupListeners() {
        // Home: AllRecipesActivity (View All)
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, AllRecipesActivity.class);
            startActivity(intent);
        });

        // Search: RecipeFinderActivity
        navSearch.setOnClickListener(v -> {
            Intent intent = new Intent(this, RecipeFinderActivity.class);
            startActivity(intent);
        });

        // Add: SubmitRecipeActivity
        navAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, SubmitRecipeActivity.class);
            startActivity(intent);
        });

        // Favorite: FavoriteRecipesActivity
        navFavorite.setOnClickListener(v -> {
            Intent intent = new Intent(this, FavoriteRecipesActivity.class);
            startActivity(intent);
        });

        // Profile: MyRecipeSubmissionsActivity
        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyRecipeSubmissionsActivity.class);
            startActivity(intent);
        });
    }
    
    private void setupFeaturedRecipes() {
        // Initialize recipe list
        recipeList = new ArrayList<>();
        // Mock data removed/cleared by loadFeaturedRecipes

        // Setup GridLayoutManager for 2 columns with custom span
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // If it's the 3rd item (index 2), make it span 2 columns (full width)
                // Otherwise span 1 column
                return (position == 2) ? 2 : 1;
            }
        });

        rvFeaturedRecipes.setLayoutManager(layoutManager);

        // Setup adapter
        adapter = new RecipeCardAdapter(recipeList, this);
        rvFeaturedRecipes.setAdapter(adapter);
    }
    
    private void loadFeaturedRecipes() {
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        Call<FeaturedRecipeResponse> call = apiService.getFeaturedRecipes();
        call.enqueue(new Callback<FeaturedRecipeResponse>() {
            @Override
            public void onResponse(Call<FeaturedRecipeResponse> call, Response<FeaturedRecipeResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Recipe> recipes = response.body().getData();
                    if (recipes != null) {
                        recipeList.clear();
                        recipeList.addAll(recipes);
                        adapter.notifyDataSetChanged();
                        
                        // Check favorite status for each item
                        checkFavoriteStatusForList();
                    }
                } else {
                     // Keep empty or show error? For now silent fail or toast
                }
            }
            @Override
            public void onFailure(Call<FeaturedRecipeResponse> call, Throwable t) {
                Toast.makeText(RecipeMenuActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkFavoriteStatusForList() {
        String token = sessionManager.getAuthToken();
        if (token == null || recipeList.isEmpty()) return;
        
        final String authToken = "Bearer " + token;
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        
        for (int i = 0; i < recipeList.size(); i++) {
            final int position = i;
            final Recipe recipe = recipeList.get(i);
            
            apiService.checkFavorite(authToken, recipe.getId()).enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (isFinishing() || isDestroyed()) return;
                    if (response.isSuccessful() && response.body() != null) {
                        boolean isFav = response.body().isFavorite();
                        // Update safely
                        if (position < recipeList.size() && recipeList.get(position).getId() == recipe.getId()) {
                            recipeList.get(position).setFavorite(isFav);
                            adapter.notifyItemChanged(position);
                        }
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    // Ignore
                }
            });
        }
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        // Map models.Recipe to com.mercusuar.alvinbasari.recipe.RecipeResponse.Recipe
        com.mercusuar.alvinbasari.recipe.RecipeResponse.Recipe detailRecipe = 
                new com.mercusuar.alvinbasari.recipe.RecipeResponse.Recipe();
        
        detailRecipe.setIdMeal(String.valueOf(recipe.getId()));
        detailRecipe.setStrMeal(recipe.getName());
        detailRecipe.setStrCategory(recipe.getCategory());
        detailRecipe.setStrArea(recipe.getArea());
        detailRecipe.setStrInstructions(recipe.getInstructions());
        detailRecipe.setStrMealThumb(recipe.getImageUrl());
        detailRecipe.setStrYoutube(recipe.getYoutubeUrl());
        detailRecipe.setSubmittedBy(recipe.getSubmittedBy() != null ? recipe.getSubmittedBy() : "Admin"); 
        
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE, detailRecipe);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Recipe recipe) {
        String token = sessionManager.getAuthToken();
        if (token == null) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String authToken = "Bearer " + token;
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        
        if (recipe.isFavorite()) {
            // Remove
            apiService.removeFromFavorite(authToken, recipe.getId()).enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        recipe.setFavorite(false);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(RecipeMenuActivity.this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(RecipeMenuActivity.this, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(RecipeMenuActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add
            apiService.addToFavorite(authToken, recipe.getId()).enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        recipe.setFavorite(true);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(RecipeMenuActivity.this, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(RecipeMenuActivity.this, "Gagal menambahkan", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(RecipeMenuActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadCategories() {
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        apiService.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Category> categories = response.body().getCategories();
                    if (categories != null) {
                        populateCategories(categories);
                    }
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                // Silent fail or default categories
            }
        });
    }

    private void populateCategories(List<Category> categories) {
        if (isFinishing() || isDestroyed()) return;
        linearLayoutCategories.removeAllViews(); // Clear existing

        // Determine how many to show (max 3)
        int maxShow = Math.min(categories.size(), 3);

        for (int i = 0; i < maxShow; i++) {
            addCategoryChip(categories.get(i));
        }

        // Add "Lainnya" if there are more than 3 categories (or even if just 1, to access full list?)
        // User said "3 card dan 1 card lainnya", implying always show "Lainnya" or as needed.
        // Let's show "Lainnya" if there's at least one category, effectively making it the access point.
        // Assuming we always want the "See All" option.
        addMoreChip();
    }

    private void addMoreChip() {
        MaterialCardView cardView = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, 
                dpToPx(70) // Increased height slightly for better spacing
        );
        params.weight = 1.0f;
        params.setMargins(dpToPx(4), 0, dpToPx(4), 0); // Reduced margins, let weight handle distribution
        cardView.setLayoutParams(params);
        cardView.setRadius(dpToPx(12));
        cardView.setCardElevation(dpToPx(2));
        cardView.setCardBackgroundColor(getResources().getColor(R.color.white));
        cardView.setClickable(true);
        cardView.setFocusable(true);
        cardView.setForeground(getResources().getDrawable(R.drawable.card_ripple_effect));

        android.widget.RelativeLayout container = new android.widget.RelativeLayout(this);
        container.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));

        ImageView icon = new ImageView(this);
        android.widget.RelativeLayout.LayoutParams iconParams = new android.widget.RelativeLayout.LayoutParams(
                dpToPx(36), dpToPx(36)
        );
        iconParams.addRule(android.widget.RelativeLayout.CENTER_HORIZONTAL);
        iconParams.topMargin = dpToPx(4);
        icon.setLayoutParams(iconParams);
        icon.setImageResource(R.drawable.ic_more_grid); // Create this drawable
        icon.setColorFilter(getResources().getColor(R.color.colorPrimary));

        TextView text = new TextView(this);
        android.widget.RelativeLayout.LayoutParams textParams = new android.widget.RelativeLayout.LayoutParams(
                android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
                android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM);
        textParams.addRule(android.widget.RelativeLayout.CENTER_HORIZONTAL);
        text.setLayoutParams(textParams);
        text.setText("Lainnya");
        text.setTextSize(8);
        text.setTextColor(getResources().getColor(R.color.black));
        text.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

        container.addView(icon);
        container.addView(text);
        cardView.addView(container);

        cardView.setOnClickListener(v -> {
            CategoryBottomSheetFragment bottomSheet = new CategoryBottomSheetFragment();
            bottomSheet.show(getSupportFragmentManager(), "CategoryBottomSheet");
        });

        linearLayoutCategories.addView(cardView);
    }

    private void addCategoryChip(Category category) {
        if (isFinishing() || isDestroyed()) return;
        // Create MaterialCardView
        MaterialCardView cardView = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,          // Width 0 for weight
                dpToPx(70)  // Height
        );
        params.weight = 1.0f;
        params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
        cardView.setLayoutParams(params);
        cardView.setRadius(dpToPx(12));
        cardView.setCardElevation(dpToPx(2));
        cardView.setCardBackgroundColor(getResources().getColor(R.color.white)); // Or a distinct color
        cardView.setClickable(true);
        cardView.setFocusable(true);
        cardView.setForeground(getResources().getDrawable(R.drawable.card_ripple_effect));

        // Create RelativeLayout container
        android.widget.RelativeLayout container = new android.widget.RelativeLayout(this);
        container.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
        
        // Icon
        ImageView icon = new ImageView(this);
        icon.setId(View.generateViewId());
        android.widget.RelativeLayout.LayoutParams iconParams = new android.widget.RelativeLayout.LayoutParams(
                dpToPx(36), dpToPx(36)
        );
        iconParams.addRule(android.widget.RelativeLayout.CENTER_HORIZONTAL);
        iconParams.topMargin = dpToPx(4);
        icon.setLayoutParams(iconParams);
        
        // Load icon using Glide
        if (category.getIconUrl() != null && !category.getIconUrl().isEmpty()) {
            String iconUrl = category.getIconUrl();
            android.util.Log.d("RecipeMenu", "Loading category icon: " + iconUrl);
            
            // Fix for localhost on Android Emulator
            if (iconUrl.contains("localhost")) {
                iconUrl = iconUrl.replace("localhost", "10.0.2.2");
                android.util.Log.d("RecipeMenu", "Modified icon URL: " + iconUrl);
            }

            // Clear the tint logic applied for the default icon
            icon.clearColorFilter();

            com.bumptech.glide.Glide.with(this)
                .load(iconUrl)
                .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                    @Override
                    public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                        android.util.Log.e("RecipeMenu", "Glide Load Failed for " + model, e);
                        return false; 
                    }

                    @Override
                    public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                        return false;
                    }
                })
                .placeholder(R.drawable.ic_list)
                .error(R.drawable.ic_list)
                .override(120, 120) // Limit icon memory usage
                .centerCrop()
                .into(icon);
        } else {
            android.util.Log.d("RecipeMenu", "Icon URL is empty for " + category.getName());
            icon.setImageResource(R.drawable.ic_list);
            icon.setColorFilter(getResources().getColor(R.color.colorPrimary)); 
        }

        // Text
        TextView text = new TextView(this);
        android.widget.RelativeLayout.LayoutParams textParams = new android.widget.RelativeLayout.LayoutParams(
                android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
                android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM);
        textParams.addRule(android.widget.RelativeLayout.CENTER_HORIZONTAL);
        text.setLayoutParams(textParams);
        text.setText(category.getName());
        text.setTextSize(8); // sp
        text.setTextColor(getResources().getColor(R.color.black));
        text.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        text.setMaxLines(2);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);

        // Add to container
        container.addView(icon);
        container.addView(text);
        
        // Add container to card
        cardView.addView(container);

        // Click listener
        cardView.setOnClickListener(v -> {
            Intent intentAll = new Intent(RecipeMenuActivity.this, AllRecipesActivity.class);
            intentAll.putExtra("EXTRA_QUERY", category.getName());
            startActivity(intentAll);
        });

        linearLayoutCategories.addView(cardView);
    }

    private int dpToPx(int dp) {
         return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
