package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;

/**
 * Response model untuk operasi favorit
 */
public class FavoriteResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("is_favorite")
    private boolean isFavorite;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public boolean isFavorite() {
        return isFavorite;
    }
}
