package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;

/**
 * Response dari submit resep
 * {
 *   "status": "success",
 *   "message": "Resep berhasil diajukan...",
 *   "recipe_id": 123
 * }
 */
public class RecipeSubmitResponse {
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("recipe_id")
    private int recipeId;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public boolean isSuccess() {
        return "success".equalsIgnoreCase(status);
    }
}
