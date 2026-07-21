package com.mercusuar.alvinbasari.recipe;

import android.content.Context;
import com.mercusuar.alvinbasari.util.SessionManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity untuk melihat daftar resep yang diajukan oleh user
 * Menampilkan status setiap pengajuan (pending, approved, rejected)
 */
public class MyRecipeSubmissionsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textEmpty;

    private SubmissionAdapter adapter;
    private List<MySubmissionsResponse.Submission> submissionList;

    private RecipeApiService recipeApiService;
    private String authToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_submissions);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get auth token using SessionManager
        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getAuthToken();
        authToken = (token != null) ? "Bearer " + token : "";

        recipeApiService = RetrofitClient.getRecipeApiService();

        setupViews();
        setupListeners();
        setupRecyclerView();
        loadSubmissions();
    }



    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewSubmissions);
        progressBar = findViewById(R.id.progressBar);
        textEmpty = findViewById(R.id.textEmpty);
    }

    private void setupListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        submissionList = new ArrayList<>();
        adapter = new SubmissionAdapter(submissionList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadSubmissions() {
        progressBar.setVisibility(View.VISIBLE);
        textEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        recipeApiService.getMySubmissions(authToken).enqueue(new Callback<MySubmissionsResponse>() {
            @Override
            public void onResponse(Call<MySubmissionsResponse> call, Response<MySubmissionsResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<MySubmissionsResponse.Submission> submissions = response.body().getSubmissions();
                    
                    if (submissions.isEmpty()) {
                        textEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        textEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        submissionList.clear();
                        submissionList.addAll(submissions);
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    textEmpty.setText("Gagal memuat data");
                    textEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<MySubmissionsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                textEmpty.setText("Koneksi gagal: " + t.getMessage());
                textEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(MyRecipeSubmissionsActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Inner Adapter class untuk menampilkan list submission
     */
    private static class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.ViewHolder> {
        
        private final List<MySubmissionsResponse.Submission> submissions;

        SubmissionAdapter(List<MySubmissionsResponse.Submission> submissions) {
            this.submissions = submissions;
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_submission, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            MySubmissionsResponse.Submission item = submissions.get(position);
            
            holder.textName.setText(item.getName());
            holder.textCategory.setText(item.getCategory());
            holder.textStatus.setText(item.getStatusLabel());
            holder.textStatus.setTextColor(item.getStatusColor());
            holder.textDate.setText(item.getCreatedAt());

            // Show admin notes if rejected
            String notes = item.getAdminNotes();
            if (notes != null && !notes.isEmpty() && "rejected".equalsIgnoreCase(item.getStatus())) {
                holder.textNotes.setVisibility(View.VISIBLE);
                holder.textNotes.setText("Catatan: " + notes);
            } else {
                holder.textNotes.setVisibility(View.GONE);
            }
            // Action Buttons Logic
            com.google.android.material.button.MaterialButton btnFix = holder.btnActionFix;
            com.google.android.material.button.MaterialButton btnView = holder.btnActionView;

            if ("rejected".equalsIgnoreCase(item.getStatus())) {
                btnFix.setVisibility(View.VISIBLE);
                btnFix.setText("Perbaiki");
                btnView.setVisibility(View.GONE);
                
                btnFix.setOnClickListener(v -> {
                    android.content.Intent intent = new android.content.Intent(holder.itemView.getContext(), SubmitRecipeActivity.class);
                    // Pass ID to load full data for editing
                    intent.putExtra("EXTRA_EDIT_RECIPE_ID", item.getId());
                    holder.itemView.getContext().startActivity(intent);
                });

            } else if ("approved".equalsIgnoreCase(item.getStatus())) {
                // Approved: Show BOTH "Lihat Resep" and "Edit"
                btnFix.setVisibility(View.VISIBLE);
                btnFix.setText("Edit"); // Reuse fix button for edit
                btnView.setVisibility(View.VISIBLE);

                // Edit Action for Approved (Needs Confirmation)
                btnFix.setOnClickListener(v -> {
                    new androidx.appcompat.app.AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle("Edit Resep?")
                        .setMessage("Mengedit resep yang sudah disetujui akan mengubah statusnya menjadi 'Pending' dan memerlukan verifikasi ulang oleh admin. Lanjutkan?")
                        .setPositiveButton("Ya, Edit", (dialog, which) -> {
                            android.content.Intent intent = new android.content.Intent(holder.itemView.getContext(), SubmitRecipeActivity.class);
                            intent.putExtra("EXTRA_EDIT_RECIPE_ID", item.getId());
                            holder.itemView.getContext().startActivity(intent);
                        })
                        .setNegativeButton("Batal", null)
                        .show();
                });

                // Detail Action
                btnView.setOnClickListener(v -> {
                     android.content.Intent intent = new android.content.Intent(holder.itemView.getContext(), com.mercusuar.alvinbasari.RecipeDetailActivity.class);
                     com.mercusuar.alvinbasari.recipe.RecipeResponse.Recipe dummyRecipe = new com.mercusuar.alvinbasari.recipe.RecipeResponse.Recipe();
                     dummyRecipe.setIdMeal(String.valueOf(item.getId()));
                     dummyRecipe.setStrMeal(item.getName());
                     dummyRecipe.setStrCategory(item.getCategory());
                     intent.putExtra(com.mercusuar.alvinbasari.RecipeDetailActivity.EXTRA_RECIPE, dummyRecipe);
                     holder.itemView.getContext().startActivity(intent);
                });

            } else {
                // Pending - No actions allowed usually, or maybe withdraw?
                btnFix.setVisibility(View.GONE);
                btnView.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return submissions.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView textName, textCategory, textStatus, textDate, textNotes;
            com.google.android.material.button.MaterialButton btnActionFix, btnActionView;

            ViewHolder(View view) {
                super(view);
                textName = view.findViewById(R.id.textSubmissionName);
                textCategory = view.findViewById(R.id.textSubmissionCategory);
                textStatus = view.findViewById(R.id.textSubmissionStatus);
                textDate = view.findViewById(R.id.textSubmissionDate);
                textNotes = view.findViewById(R.id.textSubmissionNotes);
                btnActionFix = view.findViewById(R.id.btnActionFix);
                btnActionView = view.findViewById(R.id.btnActionView);
            }
        }
    }
}
