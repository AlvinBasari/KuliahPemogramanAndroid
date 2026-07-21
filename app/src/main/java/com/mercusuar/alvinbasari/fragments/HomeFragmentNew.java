package com.mercusuar.alvinbasari.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.adapters.RecipeCardAdapter;
import com.mercusuar.alvinbasari.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class HomeFragmentNew extends Fragment implements RecipeCardAdapter.OnRecipeClickListener {

    private RecyclerView rvFeaturedRecipes;
    private RecipeCardAdapter adapter;
    private List<Recipe> recipeList;
    private TextView tvGreeting;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_new, container, false);

        // Initialize views
        tvGreeting = view.findViewById(R.id.tvGreeting);
        rvFeaturedRecipes = view.findViewById(R.id.rvFeaturedRecipes);

        // Set greeting (TODO: Get from SharedPreferences or API)
        tvGreeting.setText("Hi, User");

        // Setup category buttons
        setupCategoryButtons(view);

        // Setup RecyclerView
        setupFeaturedRecipes();

        return view;
    }

    private void setupCategoryButtons(View view) {
        MaterialCardView btnLihatSemua = view.findViewById(R.id.btnLihatSemua);
        MaterialCardView btnFavorit = view.findViewById(R.id.btnFavorit);
        MaterialCardView btnCariResep = view.findViewById(R.id.btnCariResep);
        MaterialCardView btnAjukanResep = view.findViewById(R.id.btnAjukanResep);
        MaterialCardView btnPengajuanSaya = view.findViewById(R.id.btnPengajuanSaya);

        btnLihatSemua.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Lihat Semua Resep", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to all recipes activity
        });

        btnFavorit.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Favorit Saya", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to favorites activity
        });

        btnCariResep.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Cari Resep", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to search activity
            Intent intent = new Intent(getActivity(), com.mercusuar.alvinbasari.recipe.RecipeMenuActivity.class);
            startActivity(intent);
        });

        btnAjukanResep.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Ajukan Resep", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to submit recipe activity
        });

        btnPengajuanSaya.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Lihat Pengajuan Saya", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to my submissions activity
        });
    }

    private void setupFeaturedRecipes() {
        // Initialize recipe list with mock data
        recipeList = new ArrayList<>();
        recipeList.add(new Recipe(1, "Nasi Goreng Spesial", "Indonesian", "", "Nasi goreng khas Indonesia dengan bumbu rahasia yang lezat", ""));
        recipeList.add(new Recipe(2, "Rendang Sapi", "Indonesian", "", "Rendang daging sapi empuk dengan bumbu rempah yang kaya", ""));
        recipeList.add(new Recipe(3, "Soto Ayam", "Soup", "", "Soto ayam kuah kuning segar dengan rempah-rempah pilihan", ""));

        // Setup GridLayoutManager for 2 columns with custom span
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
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

        // TODO: Load data from API
        // loadFeaturedRecipes();
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        Toast.makeText(getContext(), "Clicked: " + recipe.getName(), Toast.LENGTH_SHORT).show();
        // TODO: Navigate to recipe detail activity
    }

    @Override
    public void onFavoriteClick(Recipe recipe) {
        recipe.setFavorite(!recipe.isFavorite());
        Toast.makeText(getContext(), 
                recipe.isFavorite() ? "Added to favorites" : "Removed from favorites", 
                Toast.LENGTH_SHORT).show();
        // TODO: Update favorite status in API
    }
}
