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

import java.util.List;

/**
 * Ini adalah kelas Adapter untuk RecyclerView di RecipeFinderActivity.
 * Saya merancang kelas ini untuk menjadi jembatan antara sumber data (List<Recipe>)
 * dan tampilan daftar (RecyclerView). Adapter ini bertanggung jawab untuk membuat
 * dan mengisi setiap item dalam daftar resep.
 */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<RecipeFinder.Recipe> recipeList;
    private Context context;

    /**
     * Konstruktor untuk RecipeAdapter.
     * @param context Konteks dari Activity yang memanggil, diperlukan untuk Glide dan Intent.
     * @param recipeList Daftar awal resep yang akan ditampilkan.
     */
    public RecipeAdapter(Context context, List<RecipeFinder.Recipe> recipeList) {
        this.context = context;
        this.recipeList = recipeList;
    }

    /**
     * Metode ini saya buat untuk memperbarui daftar resep di adapter
     * setelah data baru didapatkan dari API.
     * @param newRecipeList Daftar resep yang baru.
     */
    public void setRecipeList(List<RecipeFinder.Recipe> newRecipeList) {
        this.recipeList = newRecipeList;
        // Memberi tahu adapter bahwa data telah berubah, sehingga RecyclerView akan me-render ulang.
        notifyDataSetChanged();
    }

    /**
     * Metode ini dipanggil oleh RecyclerView saat perlu membuat ViewHolder baru.
     * Di sini saya me-inflate (mengubah XML menjadi objek View) layout item_recipe.xml
     * untuk setiap baris dalam daftar.
     */
    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    /**
     * Metode ini dipanggil oleh RecyclerView untuk menampilkan data pada posisi tertentu.
     * Di sinilah saya "mengikat" data dari objek Recipe ke komponen UI di dalam ViewHolder.
     */
    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        // Mengambil objek resep pada posisi saat ini.
        RecipeFinder.Recipe recipe = recipeList.get(position);

        // Mengatur teks untuk nama makanan, kategori, dan area.
        holder.textViewMealName.setText(recipe.strMeal);
        holder.textViewCategoryArea.setText(String.format("%s | %s", recipe.strCategory, recipe.strArea));

        // Membatasi panjang teks instruksi untuk ringkasan.
        String instructionsSummary = recipe.strInstructions;
        if (instructionsSummary.length() > 100) {
            instructionsSummary = instructionsSummary.substring(0, 100) + "...";
        }
        holder.textViewInstructions.setText(instructionsSummary);

        // Menampilkan ringkasan bahan-bahan (misalnya, 3 bahan pertama).
        StringBuilder ingredientsSummary = new StringBuilder("Bahan: ");
        for (int i = 0; i < recipe.ingredients.size() && i < 3; i++) {
            if (i > 0) ingredientsSummary.append(", ");
            ingredientsSummary.append(recipe.ingredients.get(i));
        }
        if (recipe.ingredients.size() > 3) ingredientsSummary.append("...");
        holder.textViewIngredients.setText(ingredientsSummary.toString());

        // KODE PENTING: Menggunakan library Glide untuk memuat gambar dari URL.
        // Glide sangat efisien karena melakukan caching dan loading di background thread.
        if (recipe.strMealThumb != null && !recipe.strMealThumb.isEmpty()) {
            Glide.with(context)
                    .load(recipe.strMealThumb)
                    .placeholder(android.R.drawable.ic_menu_gallery) // Gambar yang tampil saat loading.
                    .error(android.R.drawable.ic_dialog_alert)       // Gambar yang tampil jika gagal load.
                    .into(holder.imageViewRecipeThumb);
        } else {
            // Jika tidak ada URL gambar, tampilkan gambar placeholder.
            holder.imageViewRecipeThumb.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Mendaftarkan OnClickListener untuk setiap item.
        // Saat item diklik, ia akan membuka RecipeDetailActivity dan mengirim data resep.
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE, recipe);
            context.startActivity(intent);
        });
    }

    /**
     * Metode ini mengembalikan jumlah total item dalam daftar.
     * RecyclerView menggunakan ini untuk mengetahui berapa banyak item yang harus ditampilkan.
     */
    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    /**
     * Inner class ViewHolder ini saya gunakan untuk menyimpan referensi ke komponen-komponen
     * UI dari satu item resep (satu baris di RecyclerView).
     * Pola ViewHolder ini sangat penting untuk performa karena menghindari panggilan
     * `findViewById()` yang berulang setiap kali item di-scroll.
     */
    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewRecipeThumb;
        TextView textViewMealName;
        TextView textViewCategoryArea;
        TextView textViewInstructions;
        TextView textViewIngredients;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            // Menghubungkan variabel dengan komponen UI dari layout item_recipe.xml.
            imageViewRecipeThumb = itemView.findViewById(R.id.imageViewRecipeThumb);
            textViewMealName = itemView.findViewById(R.id.textViewMealName);
            textViewCategoryArea = itemView.findViewById(R.id.textViewCategoryArea);
            textViewInstructions = itemView.findViewById(R.id.textViewInstructions);
            textViewIngredients = itemView.findViewById(R.id.textViewIngredients);
        }
    }
}
