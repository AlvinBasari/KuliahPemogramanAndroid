package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Response dari API search dan detail resep
 * Struktur JSON yang diterima:
 * {
 *   "meals": [
 *     {
 *       "idMeal": "1",
 *       "strMeal": "Nasi Goreng",
 *       "strCategory": "Indonesian",
 *       ...
 *     }
 *   ]
 * }
 */
public class RecipeResponse {
    
    @SerializedName("meals")
    private List<Recipe> meals;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("meal")
    private Recipe meal; // Untuk response detail single recipe

    public List<Recipe> getMeals() {
        return meals != null ? meals : new ArrayList<>();
    }

    public String getStatus() {
        return status;
    }

    public Recipe getMeal() {
        return meal;
    }

    /**
     * Model data Resep
     * Menggunakan nama field yang sama dengan TheMealDB untuk kompatibilitas
     */
    public static class Recipe implements Serializable {
        @SerializedName("idMeal")
        private String idMeal;

        @SerializedName("strMeal")
        private String strMeal;

        @SerializedName("strDescription")
        private String strDescription;

        @SerializedName("strCategory")
        private String strCategory;

        @SerializedName("strArea")
        private String strArea;

        @SerializedName("strInstructions")
        private String strInstructions;

        @SerializedName("strMealThumb")
        private String strMealThumb;

        @SerializedName("strYoutube")
        private String strYoutube;

        @SerializedName("ingredients")
        private List<String> ingredients;

        @SerializedName("measures")
        private List<String> measures;

        @SerializedName("submitted_by")
        private String submittedBy;

        // Getters
        public String getIdMeal() {
            return idMeal;
        }

        public String getStrMeal() {
            return strMeal;
        }

        public String getStrDescription() {
            return strDescription != null ? strDescription : "";
        }

        public String getStrCategory() {
            return strCategory;
        }

        public String getStrArea() {
            return strArea != null ? strArea : "";
        }

        public String getStrInstructions() {
            return strInstructions;
        }

        public String getStrMealThumb() {
            return strMealThumb;
        }

        public String getStrYoutube() {
            return strYoutube;
        }

        public List<String> getIngredients() {
            return ingredients != null ? ingredients : new ArrayList<>();
        }

        public List<String> getMeasures() {
            return measures != null ? measures : new ArrayList<>();
        }

        public String getSubmittedBy() {
            return submittedBy != null ? submittedBy : "Admin";
        }

        // Setters for manual mapping
        public void setIdMeal(String idMeal) { this.idMeal = idMeal; }
        public void setStrMeal(String strMeal) { this.strMeal = strMeal; }
        public void setStrDescription(String strDescription) { this.strDescription = strDescription; }
        public void setStrCategory(String strCategory) { this.strCategory = strCategory; }
        public void setStrArea(String strArea) { this.strArea = strArea; }
        public void setStrInstructions(String strInstructions) { this.strInstructions = strInstructions; }
        public void setStrMealThumb(String strMealThumb) { this.strMealThumb = strMealThumb; }
        public void setStrYoutube(String strYoutube) { this.strYoutube = strYoutube; }
        public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }
        public void setMeasures(List<String> measures) { this.measures = measures; }
        public void setSubmittedBy(String submittedBy) { this.submittedBy = submittedBy; }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Nama: ").append(strMeal).append("\n");
            sb.append("Kategori: ").append(strCategory).append("\n");
            sb.append("Asal: ").append(getStrArea()).append("\n");
            sb.append("\nBahan-bahan:\n");
            List<String> ings = getIngredients();
            List<String> meas = getMeasures();
            for (int i = 0; i < ings.size(); i++) {
                if (!ings.get(i).isEmpty()) {
                    sb.append("- ").append(ings.get(i));
                    if (i < meas.size() && !meas.get(i).isEmpty()) {
                        sb.append(" (").append(meas.get(i)).append(")");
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
}
