package com.mercusuar.alvinbasari.network;

import com.mercusuar.alvinbasari.recipe.RecipeResponse;
import com.mercusuar.alvinbasari.recipe.RecipeSubmitRequest;
import com.mercusuar.alvinbasari.recipe.RecipeSubmitResponse;
import com.mercusuar.alvinbasari.recipe.MySubmissionsResponse;
import com.mercusuar.alvinbasari.recipe.FavoriteResponse;
import com.mercusuar.alvinbasari.recipe.FeaturedRecipeResponse;
import com.mercusuar.alvinbasari.model.CategoriesResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Interface Retrofit untuk API Resep
 * Endpoints:
 * - GET /api/recipe/search.php?q={keyword} - Cari resep
 * - GET /api/recipe/detail.php?id={id} - Detail resep
 * - POST /api/recipe/submit.php - Submit resep baru (authenticated)
 * - GET /api/recipe/my_submissions.php - Lihat pengajuan user (authenticated)
 * - GET /api/recipe/favorites.php - Daftar favorit user (authenticated)
 * - POST /api/recipe/favorite_add.php - Tambah ke favorit (authenticated)
 * - POST /api/recipe/favorite_remove.php - Hapus dari favorit (authenticated)
 */
public interface RecipeApiService {

    /**
     * Mencari resep berdasarkan keyword
     */
    @GET("api/recipe/search.php")
    Call<RecipeResponse> searchRecipes(
        @Query("q") String keyword,
        @Query("page") int page
    );

    /**
     * Mendapatkan detail resep berdasarkan ID
     */
    @GET("api/recipe/detail.php")
    Call<RecipeResponse> getRecipeDetail(
        @Header("Authorization") String token,
        @Query("id") int id
    );

    /**
     * Submit resep baru (memerlukan authentication)
     */
    @POST("api/recipe/submit.php")
    Call<RecipeSubmitResponse> submitRecipe(
        @Header("Authorization") String token,
        @Body RecipeSubmitRequest request
    );

    /**
     * Mendapatkan daftar pengajuan resep user
     */
    @GET("api/recipe/my_submissions.php")
    Call<MySubmissionsResponse> getMySubmissions(@Header("Authorization") String token);

    @FormUrlEncoded
    @POST("api/update_fcm_token.php")
    Call<Void> updateFcmToken(
            @Header("Authorization") String authToken,
            @Field("user_id") String userId,
            @Field("fcm_token") String token
    );

    // ==================== FAVORITE ENDPOINTS ====================

    /**
     * Mendapatkan daftar resep favorit user
     */
    @GET("api/recipe/favorites.php")
    Call<RecipeResponse> getFavorites(@Header("Authorization") String token);

    /**
     * Menambahkan resep ke favorit
     */
    @POST("api/recipe/favorite_add.php")
    Call<FavoriteResponse> addToFavorite(
        @Header("Authorization") String token,
        @Query("recipe_id") int recipeId
    );

    /**
     * Menghapus resep dari favorit
     */
    @POST("api/recipe/favorite_remove.php")
    Call<FavoriteResponse> removeFromFavorite(
        @Header("Authorization") String token,
        @Query("recipe_id") int recipeId
    );

    /**
     * Mengecek apakah resep ada di favorit
     */
    @GET("api/recipe/favorite_check.php")
    Call<FavoriteResponse> checkFavorite(
        @Header("Authorization") String token,
        @Query("recipe_id") int recipeId
    );

    /**
     * Mendapatkan daftar resep pilihan admin (featured)
     */
    @GET("api/featured_recipes.php")
    Call<FeaturedRecipeResponse> getFeaturedRecipes();

    /**
     * Mendapatkan daftar kategori resep
     */
    @GET("api/categories.php")
    Call<CategoriesResponse> getCategories();
}

