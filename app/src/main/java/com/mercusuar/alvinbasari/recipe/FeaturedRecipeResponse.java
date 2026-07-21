package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;
import com.mercusuar.alvinbasari.models.Recipe;
import java.util.List;

public class FeaturedRecipeResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Recipe> data;

    @SerializedName("count")
    private int count;

    public boolean isSuccess() {
        return success;
    }

    public List<Recipe> getData() {
        return data;
    }

    public int getCount() {
        return count;
    }
}
