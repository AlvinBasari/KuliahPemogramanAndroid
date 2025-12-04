package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE = "extra_recipe";

    private ImageView imageViewDetailThumb;
    private TextView textViewDetailMealName;
    private TextView textViewDetailCategoryArea;
    private TextView textViewDetailIngredients;
    private TextView textViewDetailInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        setupViews();

        RecipeFinder.Recipe recipe = (RecipeFinder.Recipe) getIntent().getSerializableExtra(EXTRA_RECIPE);

        if (recipe != null) {
            displayRecipeDetails(recipe);
        } else {
            Toast.makeText(this, "Gagal memuat detail resep.", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if no recipe data
        }
    }

    private void setupViews() {
        imageViewDetailThumb = findViewById(R.id.imageViewDetailThumb);
        textViewDetailMealName = findViewById(R.id.textViewDetailMealName);
        textViewDetailCategoryArea = findViewById(R.id.textViewDetailCategoryArea);
        textViewDetailIngredients = findViewById(R.id.textViewDetailIngredients);
        textViewDetailInstructions = findViewById(R.id.textViewDetailInstructions);
    }

    private void displayRecipeDetails(RecipeFinder.Recipe recipe) {
        // Load image using Glide
        if (recipe.strMealThumb != null && !recipe.strMealThumb.isEmpty()) {
            Glide.with(this)
                    .load(recipe.strMealThumb)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_dialog_alert)
                    .into(imageViewDetailThumb);
        } else {
            imageViewDetailThumb.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        textViewDetailMealName.setText(recipe.strMeal);
        textViewDetailCategoryArea.setText(String.format("%s | %s", recipe.strCategory, recipe.strArea));


        StringBuilder ingredientsText = new StringBuilder();
        for (int i = 0; i < recipe.ingredients.size(); i++) {
            if (!recipe.ingredients.get(i).isEmpty()) {
                ingredientsText.append("\u2022 ").append(recipe.ingredients.get(i));
                if (i < recipe.measures.size() && !recipe.measures.get(i).isEmpty()) {
                    ingredientsText.append(" (").append(recipe.measures.get(i)).append(")");
                }
                ingredientsText.append("\n");
            }
        }
        textViewDetailIngredients.setText(ingredientsText.toString());

        textViewDetailInstructions.setText(recipe.strInstructions);
    }
}
