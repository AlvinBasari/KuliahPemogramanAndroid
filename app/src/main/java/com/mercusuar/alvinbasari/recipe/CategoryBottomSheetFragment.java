package com.mercusuar.alvinbasari.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.adapters.CategoryAdapter;
import com.mercusuar.alvinbasari.model.Category;
import com.mercusuar.alvinbasari.model.CategoriesResponse;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryBottomSheetFragment extends BottomSheetDialogFragment {

    private RecyclerView rvAllCategories;
    private CategoryAdapter adapter;
    private List<Category> categoryList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_bottom_sheet, container, false);
        
        rvAllCategories = view.findViewById(R.id.rvAllCategories);
        setupRecyclerView();
        loadCategories();

        return view;
    }

    private void setupRecyclerView() {
        categoryList = new ArrayList<>();
        adapter = new CategoryAdapter(getContext(), categoryList, category -> {
            // On Category Click
            Intent intent = new Intent(getContext(), AllRecipesActivity.class);
            intent.putExtra("EXTRA_QUERY", category.getName());
            startActivity(intent);
            dismiss();
        });
        
        rvAllCategories.setLayoutManager(new GridLayoutManager(getContext(), 4)); // 4 columns
        rvAllCategories.setAdapter(adapter);
    }

    private void loadCategories() {
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        apiService.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Category> categories = response.body().getCategories();
                    if (categories != null) {
                        categoryList.clear();
                        categoryList.addAll(categories);
                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                // Handle error
            }
        });
    }
}
