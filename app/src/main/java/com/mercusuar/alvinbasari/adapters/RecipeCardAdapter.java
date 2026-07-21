package com.mercusuar.alvinbasari.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.models.Recipe;

import java.util.List;

public class RecipeCardAdapter extends RecyclerView.Adapter<RecipeCardAdapter.RecipeViewHolder> {

    private static final int VIEW_TYPE_GRID = 0;
    private static final int VIEW_TYPE_FULL = 1;

    private List<Recipe> recipeList;
    private OnRecipeClickListener listener;

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
        void onFavoriteClick(Recipe recipe);
    }

    public RecipeCardAdapter(List<Recipe> recipeList, OnRecipeClickListener listener) {
        this.recipeList = recipeList;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        // Return full-width type for the 3rd item (index 2), grid type for others
        return (position == 2) ? VIEW_TYPE_FULL : VIEW_TYPE_GRID;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == VIEW_TYPE_FULL) {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_recipe_card_full, parent, false);
        } else {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_recipe_card, parent, false);
        }
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.bind(recipe);
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName;
        TextView tvRecipeCategory;
        TextView tvRecipePrice;
        ImageView ivRecipeImage;
        ImageView ivFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvRecipeCategory = itemView.findViewById(R.id.tvRecipeCategory);
            tvRecipePrice = itemView.findViewById(R.id.tvRecipePrice);
            ivRecipeImage = itemView.findViewById(R.id.ivRecipeImage);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }

        public void bind(Recipe recipe) {
            tvRecipeName.setText(recipe.getName());
            // For category, we can show a simple description or ingredients preview
            tvRecipeCategory.setText(recipe.getCategory());
            // For price, show the area/origin
            tvRecipePrice.setText(recipe.getArea());
            
            // Load image from URL using Glide
            if (recipe.getImageUrl() != null && !recipe.getImageUrl().isEmpty()) {
                com.bumptech.glide.Glide.with(itemView.getContext())
                        .load(recipe.getImageUrl())
                        .placeholder(R.drawable.logo_mercusuar)
                        .error(R.drawable.logo_mercusuar)
                        .override(400, 400) // Limit memory usage
                        .thumbnail(0.1f)
                        .centerCrop()
                        .into(ivRecipeImage);
            } else {
                ivRecipeImage.setImageResource(R.drawable.logo_mercusuar);
            }

            // Set favorite icon state
            if (recipe.isFavorite()) {
                ivFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                ivFavorite.setImageResource(R.drawable.ic_like); // Use ic_like for default/unfavorited
            }

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRecipeClick(recipe);
                }
            });

            ivFavorite.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(recipe);
                }
            });
        }
    }
}
