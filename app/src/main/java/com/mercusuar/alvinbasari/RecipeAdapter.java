package com.mercusuar.alvinbasari;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.mercusuar.alvinbasari.recipe.RecipeResponse;

import java.util.List;

/**
 * Adapter untuk RecyclerView di RecipeFinderActivity.
 * Menampilkan daftar resep dari server dalam bentuk list.
 */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<RecipeResponse.Recipe> recipeList;
    private Context context;

    public RecipeAdapter(Context context, List<RecipeResponse.Recipe> recipeList) {
        this.context = context;
        this.recipeList = recipeList;
    }

    public void setRecipeList(List<RecipeResponse.Recipe> newRecipeList) {
        this.recipeList = newRecipeList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe_grid, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        RecipeResponse.Recipe recipe = recipeList.get(position);

        holder.textViewMealName.setText(recipe.getStrMeal());
        
        // Format: Category | Area
        String categoryArea = String.format("%s | %s", 
                recipe.getStrCategory() != null ? recipe.getStrCategory() : "-", 
                recipe.getStrArea() != null ? recipe.getStrArea() : "-");
        holder.textViewCategoryArea.setText(categoryArea);

        // Load gambar dengan Glide
        String imageUrl = recipe.getStrMealThumb();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_dialog_alert)
                    .override(400, 400) // Limit memory usage
                    .thumbnail(0.1f)
                    .centerCrop()
                    .into(holder.imageViewRecipeThumb);
        } else {
            holder.imageViewRecipeThumb.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Click listener untuk buka detail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE, recipe);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewRecipeThumb;
        TextView textViewMealName;
        TextView textViewCategoryArea;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewRecipeThumb = itemView.findViewById(R.id.imageViewRecipeThumb);
            textViewMealName = itemView.findViewById(R.id.textViewMealName);
            textViewCategoryArea = itemView.findViewById(R.id.textViewCategoryArea);
        }
    }
}

