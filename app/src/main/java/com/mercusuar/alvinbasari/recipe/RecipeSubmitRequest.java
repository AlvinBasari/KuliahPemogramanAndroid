package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Request body untuk submit resep baru
 * Dikirim ke POST /api/recipe/submit.php
 */
public class RecipeSubmitRequest {
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("category")
    private String category;
    
    @SerializedName("area")
    private String area;
    
    @SerializedName("instructions")
    private String instructions;
    
    @SerializedName("image_url")
    private String imageUrl;
    
    @SerializedName("youtube_url")
    private String youtubeUrl;
    
    @SerializedName("ingredients")
    private List<Ingredient> ingredients;

    // Constructor
    public RecipeSubmitRequest(String name, String category, String area, 
                               String instructions, String imageUrl, 
                               String youtubeUrl, List<Ingredient> ingredients) {
        this.name = name;
        this.category = category;
        this.area = area;
        this.instructions = instructions;
        this.imageUrl = imageUrl;
        this.youtubeUrl = youtubeUrl;
        this.ingredients = ingredients;
    }

    // Inner class untuk ingredient dengan measure
    public static class Ingredient {
        @SerializedName("ingredient")
        private String ingredient;
        
        @SerializedName("measure")
        private String measure;

        public Ingredient(String ingredient, String measure) {
            this.ingredient = ingredient;
            this.measure = measure;
        }

        public String getIngredient() {
            return ingredient;
        }

        public String getMeasure() {
            return measure;
        }
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getArea() {
        return area;
    }

    public String getInstructions() {
        return instructions;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }
}
