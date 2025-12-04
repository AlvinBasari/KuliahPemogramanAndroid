package com.mercusuar.alvinbasari;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RecipeFinder {

    private static final String API_BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    public static class Recipe implements java.io.Serializable {
        public String idMeal;
        public String strMeal;
        public String strCategory;
        public String strArea;
        public String strInstructions;
        public String strMealThumb;
        public String strYoutube;
        public List<String> ingredients;
        public List<String> measures;

        public Recipe() {
            ingredients = new ArrayList<>();
            measures = new ArrayList<>();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Nama: ").append(strMeal).append("\n");
            sb.append("Kategori: ").append(strCategory).append("\n");
            sb.append("Asal: ").append(strArea).append("\n");
            sb.append("\nBahan-bahan:\n");
            for (int i = 0; i < ingredients.size(); i++) {
                if (!ingredients.get(i).isEmpty()) {
                    sb.append("- ").append(ingredients.get(i));
                    if (i < measures.size() && !measures.get(i).isEmpty()) {
                        sb.append(" (").append(measures.get(i)).append(")");
                    }
                    sb.append("\n");
                }
            }
            sb.append("\nInstruksi:\n").append(strInstructions).append("\n");
            if (strYoutube != null && !strYoutube.isEmpty()) {
                sb.append("Video: ").append(strYoutube).append("\n");
            }
            return sb.toString();
        }
    }

    /**
     * Mencari resep berdasarkan nama makanan.
     * @param mealName Nama makanan yang dicari.
     * @return List of Recipe objects atau null jika terjadi error/tidak ditemukan.
     * @throws Exception Jika terjadi error jaringan atau parsing JSON.
     */
    public static List<Recipe> searchRecipes(String mealName) throws Exception {
        String urlString = API_BASE_URL + "search.php?s=" + mealName;
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return parseRecipesJson(response.toString());
        } else {
            throw new Exception("HTTP Error: " + responseCode);
        }
    }

    private static List<Recipe> parseRecipesJson(String jsonResponse) throws JSONException {
        List<Recipe> recipes = new ArrayList<>();
        JSONObject jsonObject = new JSONObject(jsonResponse);
        JSONArray mealsArray = jsonObject.optJSONArray("meals");

        if (mealsArray == null) {
            return recipes; // No meals found
        }

        for (int i = 0; i < mealsArray.length(); i++) {
            JSONObject mealJson = mealsArray.getJSONObject(i);
            Recipe recipe = new Recipe();
            recipe.idMeal = mealJson.optString("idMeal");
            recipe.strMeal = mealJson.optString("strMeal");
            recipe.strCategory = mealJson.optString("strCategory");
            recipe.strArea = mealJson.optString("strArea");
            recipe.strInstructions = mealJson.optString("strInstructions");
            recipe.strMealThumb = mealJson.optString("strMealThumb");
            recipe.strYoutube = mealJson.optString("strYoutube");

            // Extract ingredients and measures
            for (int j = 1; j <= 20; j++) { // TheMealDB has up to 20 ingredients
                String ingredient = mealJson.optString("strIngredient" + j);
                String measure = mealJson.optString("strMeasure" + j);

                // Filter out null or empty strings, and also the literal string "null"
                boolean isIngredientValid = ingredient != null && !ingredient.trim().isEmpty() && !ingredient.equalsIgnoreCase("null");
                boolean isMeasureValid = measure != null && !measure.trim().isEmpty() && !measure.equalsIgnoreCase("null");

                if (isIngredientValid) {
                    recipe.ingredients.add(ingredient);
                    if (isMeasureValid) {
                        recipe.measures.add(measure);
                    } else {
                        recipe.measures.add(""); // Add empty string to maintain size consistency
                    }
                }
            }
            recipes.add(recipe);
        }
        return recipes;
    }

    // Main method for testing (optional)
    public static void main(String[] args) {
        try {
            System.out.println("Mencari resep 'Arrabiata'...");
            List<Recipe> recipes = searchRecipes("Arrabiata");
            if (recipes != null && !recipes.isEmpty()) {
                for (Recipe r : recipes) {
                    System.out.println("\n====================================");
                    System.out.println(r.toString());
                    System.out.println("====================================");
                }
            } else {
                System.out.println("Resep tidak ditemukan.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
