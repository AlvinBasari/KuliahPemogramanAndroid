package com.mercusuar.alvinbasari.recipe;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import com.mercusuar.alvinbasari.util.SessionManager;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.model.Category;
import com.mercusuar.alvinbasari.model.CategoriesResponse;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * Activity untuk mengajukan resep baru
 * User dapat mengisi form resep, upload gambar, dan submit untuk direview admin
 */
public class SubmitRecipeActivity extends AppCompatActivity {

    private EditText editRecipeName, editRecipeDescription, editArea, editYoutubeUrl;
    // editInstructions removed
    private android.widget.AutoCompleteTextView autoCompleteCategory; // Changed from Spinner
    private LinearLayout containerIngredients, containerInstructions;
    private android.widget.FrameLayout layoutImagePlaceholder;
    private LinearLayout layoutImageEmptyState; // The inner linear layout for "Tambah Foto"
    private TextView tvEditOverlay; // The "Ganti Foto" text
    private Button btnAddIngredient, btnAddInstructionStep, btnSubmitRecipe;
    private ImageView imagePreview;
    private ProgressBar progressBar;

    private String authToken;
    private Uri selectedImageUri = null;
    private File photoFile = null;
    private int editRecipeId = -1;
    private boolean isImagePopulated = false;

    // Activity Result Launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    // List categories (will be populated from API)
    private List<String> categoryList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_recipe);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get auth token using SessionManager
        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getAuthToken();
        authToken = (token != null) ? "Bearer " + token : "";

        setupActivityLaunchers();
        setupViews();
        setupCategorySpinner();
        setupListeners();
        
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
        
        // Add initial rows
        addIngredientRow();
        addInstructionKeyStep();
        
        // Load categories
        loadCategories();

        if (getIntent().hasExtra("EXTRA_EDIT_RECIPE_ID")) {
            editRecipeId = getIntent().getIntExtra("EXTRA_EDIT_RECIPE_ID", -1);
            if (editRecipeId != -1) {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Perbaiki Resep");
                }
                btnSubmitRecipe.setText("Kirim Perbaikan");
                loadRecipeForEdit(editRecipeId);
            }
        }
    }

    private void loadRecipeForEdit(int recipeId) {
        progressBar.setVisibility(View.VISIBLE);
        
        RetrofitClient.getRecipeApiService().getRecipeDetail(authToken, recipeId).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    RecipeResponse.Recipe recipe = response.body().getMeal();
                    if (recipe != null) {
                        populateForm(recipe);
                    }
                } else {
                    Toast.makeText(SubmitRecipeActivity.this, "Gagal memuat resep untuk diedit", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(SubmitRecipeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateForm(RecipeResponse.Recipe recipe) {
        editRecipeName.setText(recipe.getStrMeal());
        editRecipeDescription.setText(recipe.getStrDescription());
        autoCompleteCategory.setText(recipe.getStrCategory(), false); // false = no filter
        editArea.setText(recipe.getStrArea());
        editYoutubeUrl.setText(recipe.getStrYoutube());
        
        // Instructions
        containerInstructions.removeAllViews();
        String instructions = recipe.getStrInstructions();
        if (instructions != null && !instructions.isEmpty()) {
            String[] steps = instructions.split("\\r?\\n");
            for (String step : steps) {
                if (!step.trim().isEmpty()) {
                    // Remove leading numbers if present
                    String cleanStep = step.trim().replaceAll("^(\\d+[.)]?\\s*|Step\\s+\\d+[:.]?\\s*)", "");
                    addInstructionKeyStep(cleanStep);
                }
            }
        }
        if (containerInstructions.getChildCount() == 0) {
            addInstructionKeyStep();
        }

        // Ingredients
        containerIngredients.removeAllViews();
        List<String> ingredients = recipe.getIngredients();
        List<String> measures = recipe.getMeasures();

        for (int i = 0; i < ingredients.size(); i++) {
            String ing = ingredients.get(i);
            String meas = (measures != null && i < measures.size()) ? measures.get(i) : "";
            
            if (ing != null && !ing.trim().isEmpty()) {
                addIngredientRow(ing, meas);
            }
        }
        
        // Ensure at least one row
        if (containerIngredients.getChildCount() == 0) {
            addIngredientRow();
        }

        // Image
        String imageUrl = recipe.getStrMealThumb();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            imagePreview.setVisibility(View.VISIBLE);
            if (layoutImageEmptyState != null) {
                layoutImageEmptyState.setVisibility(View.GONE);
            }
            com.bumptech.glide.Glide.with(this).load(imageUrl).into(imagePreview);
            isImagePopulated = true;
        }
    }
    
    // Overloaded method to add instruction with text
    private void addInstructionKeyStep(String text) {
        View stepRow = LayoutInflater.from(this)
            .inflate(R.layout.item_instruction_row, containerInstructions, false);
            
        // Auto number
        int stepNum = containerInstructions.getChildCount() + 1;
        TextView tvStep = stepRow.findViewById(R.id.tvStepNumber);
        tvStep.setText(stepNum + ".");
        
        EditText editStep = stepRow.findViewById(R.id.editInstructionStep);
        if (text != null) editStep.setText(text);
        
        ImageButton btnRemove = stepRow.findViewById(R.id.btnRemoveStep);
        btnRemove.setOnClickListener(v -> {
            if (containerInstructions.getChildCount() > 1) {
                containerInstructions.removeView(stepRow);
                renumberInstructionSteps();
            } else {
                Toast.makeText(this, "Minimal 1 langkah", Toast.LENGTH_SHORT).show();
            }
        });
        
        containerInstructions.addView(stepRow);
    }

    // Add logic to addIngredientRow with params
    private void addIngredientRow(String ingredient, String measure) {
        View view = getLayoutInflater().inflate(R.layout.item_ingredient_row, containerIngredients, false);
        EditText editIngredient = view.findViewById(R.id.editIngredient);
        EditText editMeasure = view.findViewById(R.id.editMeasure);
        android.widget.ImageButton btnRemove = view.findViewById(R.id.btnRemoveIngredient);

        editIngredient.setText(ingredient);
        editMeasure.setText(measure);

        btnRemove.setOnClickListener(v -> {
            if (containerIngredients.getChildCount() > 1) {
                containerIngredients.removeView(view);
            } else {
                Toast.makeText(this, "Minimal harus ada satu bahan", Toast.LENGTH_SHORT).show();
            }
        });
        containerIngredients.addView(view);
    }

    private void setupActivityLaunchers() {
        // Gallery picker launcher
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    displaySelectedImage(selectedImageUri);
                }
            }
        );

        // Camera launcher
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success && photoFile != null) {
                    selectedImageUri = Uri.fromFile(photoFile);
                    displaySelectedImage(selectedImageUri);
                }
            }
        );

        // Permission launcher
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupViews() {
        editRecipeName = findViewById(R.id.editRecipeName);
        editRecipeDescription = findViewById(R.id.editRecipeDescription);
        editArea = findViewById(R.id.editArea);
        editYoutubeUrl = findViewById(R.id.editYoutubeUrl);
        // editInstructions = findViewById(R.id.editInstructions); // Removed
        
        // Spinner replaced by AutoCompleteTextView
        autoCompleteCategory = findViewById(R.id.autoCompleteCategory);
        
        containerIngredients = findViewById(R.id.containerIngredients);
        containerInstructions = findViewById(R.id.containerInstructions);
        
        layoutImagePlaceholder = findViewById(R.id.layoutImagePlaceholder);
        imagePreview = findViewById(R.id.imagePreview);
        layoutImageEmptyState = findViewById(R.id.layoutImageEmptyState);
        
        tvEditOverlay = findViewById(R.id.tvEditOverlay);
        
        // Wait, in previous XML I didn't give ID to the inner "Tambah Foto" layout.
        // It helps to hide it so it doesn't overlap if image is transparent.
        // For now let's rely on imagePreview being opaque (alpha 1) ON TOP of it.
        
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        btnAddInstructionStep = findViewById(R.id.btnAddInstructionStep);
        btnSubmitRecipe = findViewById(R.id.btnSubmitRecipe);
        
        // Info Button Logic
        findViewById(R.id.btnInfo).setOnClickListener(v -> showGuidanceDialog());
        
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupCategorySpinner() {
        // Didnt initialize list with "Pilih Kategori" because AutoComplete usually just shows options.
        // But we can keep it empty initially.
        // Adapter for AutoCompleteTextView
        categoryAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_dropdown_item_1line, categoryList
        );
        autoCompleteCategory.setAdapter(categoryAdapter);
        autoCompleteCategory.setKeyListener(null); // Make it read-only (selection only)
    }
    
    private void loadCategories() {
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        apiService.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Category> categories = response.body().getCategories();
                    if (categories != null) {
                        updateCategorySpinner(categories);
                    }
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Toast.makeText(SubmitRecipeActivity.this, "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCategorySpinner(List<Category> categories) {
        categoryList.clear();
        for (Category cat : categories) {
            categoryList.add(cat.getName());
        }
        categoryAdapter.notifyDataSetChanged();
    }

    private void setupListeners() {
        btnAddIngredient.setOnClickListener(v -> addIngredientRow());
        btnAddInstructionStep.setOnClickListener(v -> addInstructionKeyStep());
        btnSubmitRecipe.setOnClickListener(v -> submitRecipe());
        
        // Image picker listener (click on the big cover area)
        // Show dialog or just open gallery for simplicity? Let's use dialog to choose.
        layoutImagePlaceholder.setOnClickListener(v -> showImagePickerDialog());
    }
    
    private void showImagePickerDialog() {
        String[] options = {"Galeri", "Kamera"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Pilih Sumber Gambar")
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                     openGallery();
                } else {
                     checkCameraPermissionAndOpen();
                }
            })
            .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        try {
            photoFile = createImageFile();
            Uri photoUri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".provider",
                photoFile);
            cameraLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, "Gagal membuat file gambar", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "RECIPE_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void displaySelectedImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            imagePreview.setImageBitmap(bitmap);
            imagePreview.setAlpha(1.0f); // Make fully opaque
            
            // Show overlay
            if(tvEditOverlay != null) tvEditOverlay.setVisibility(View.VISIBLE);
            
            inputStream.close();
        } catch (IOException e) {
            Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void addInstructionKeyStep() {
        View stepRow = LayoutInflater.from(this)
            .inflate(R.layout.item_instruction_row, containerInstructions, false);
            
        // Auto number
        int stepNum = containerInstructions.getChildCount() + 1;
        TextView tvStep = stepRow.findViewById(R.id.tvStepNumber);
        tvStep.setText(stepNum + ".");
        
        ImageButton btnRemove = stepRow.findViewById(R.id.btnRemoveStep);
        btnRemove.setOnClickListener(v -> {
            if (containerInstructions.getChildCount() > 1) {
                containerInstructions.removeView(stepRow);
                renumberInstructionSteps();
            } else {
                Toast.makeText(this, "Minimal 1 langkah", Toast.LENGTH_SHORT).show();
            }
        });
        
        containerInstructions.addView(stepRow);
    }
    
    private void renumberInstructionSteps() {
        for(int i=0; i<containerInstructions.getChildCount(); i++) {
            View row = containerInstructions.getChildAt(i);
            TextView tvStep = row.findViewById(R.id.tvStepNumber);
            tvStep.setText((i+1) + ".");
        }
    }

    private void addIngredientRow() {
        View ingredientRow = LayoutInflater.from(this)
            .inflate(R.layout.item_ingredient_row, containerIngredients, false);
        
        ImageButton btnRemove = ingredientRow.findViewById(R.id.btnRemoveIngredient);
        btnRemove.setOnClickListener(v -> {
            if (containerIngredients.getChildCount() > 1) {
                containerIngredients.removeView(ingredientRow);
            } else {
                Toast.makeText(this, "Minimal harus ada satu bahan", Toast.LENGTH_SHORT).show();
            }
        });

        containerIngredients.addView(ingredientRow);
    }

    private void submitRecipe() {
        // Validate inputs
        String name = editRecipeName.getText().toString().trim();
        String description = editRecipeDescription.getText().toString().trim();
        // Get category from AutoComplete text
        String category = autoCompleteCategory.getText().toString().trim();
        String area = editArea.getText().toString().trim();
        String youtubeUrl = editYoutubeUrl.getText().toString().trim();
        String instructions = "";
        
        // Collect instructions
        StringBuilder sbInstructions = new StringBuilder();
        for(int i=0; i<containerInstructions.getChildCount(); i++) {
             View row = containerInstructions.getChildAt(i);
             // Use com.google.android.material.textfield.TextInputEditText
             EditText editStep = row.findViewById(R.id.editInstructionStep);
             String stepText = editStep.getText().toString().trim();
             
             if(!stepText.isEmpty()) {
                 if(sbInstructions.length() > 0) sbInstructions.append("\n"); // Newline separator
                 // Optionally add numbering here if API needs it? 
                 // Let's just send the text, API/Display usually handles it or we rely on the split by newline we did in DetailActivity.
                 // In DetailActivity, we implemented Regex to STRIP numbers, so we should NOT send numbers if possible, or it doesn't matter.
                 // Let's send raw text.
                 sbInstructions.append(stepText);
             }
        }
        instructions = sbInstructions.toString();

        // Validation
        if (name.isEmpty()) {
            editRecipeName.setError("Nama resep wajib diisi");
            editRecipeName.requestFocus();
            return;
        }

        if (category.isEmpty() || category.equals("Pilih Kategori")) {
            Toast.makeText(this, "Pilih kategori resep", Toast.LENGTH_SHORT).show();
            // Show dropdown
            autoCompleteCategory.showDropDown();
            return;
        }

        if (description.isEmpty()) {
            editRecipeDescription.setError("Deskripsi resep wajib diisi");
            editRecipeDescription.requestFocus();
            return;
        }

        if (description.length() > 500) {
            editRecipeDescription.setError("Deskripsi maksimal 500 karakter");
            editRecipeDescription.requestFocus();
            return;
        }

        // Check if editing
        boolean isEditing = getIntent().hasExtra("EXTRA_EDIT_RECIPE_ID");

        if (selectedImageUri == null && !isImagePopulated) {
            Toast.makeText(this, "Foto resep wajib dipilih", Toast.LENGTH_SHORT).show();
            return;
        }

        if (area.isEmpty()) {
            Toast.makeText(this, "Asal resep wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // YouTube optional, removed validation


        if (instructions.isEmpty()) {
            Toast.makeText(this, "Isi langkah memasak minimal satu langkah", Toast.LENGTH_SHORT).show();
            return;
        }

        // Collect ingredients as JSON string
        StringBuilder ingredientsJson = new StringBuilder("[");
        boolean hasIngredients = false;
        for (int i = 0; i < containerIngredients.getChildCount(); i++) {
            View row = containerIngredients.getChildAt(i);
            EditText editIngredient = row.findViewById(R.id.editIngredient);
            EditText editMeasure = row.findViewById(R.id.editMeasure);

            String ingredient = editIngredient.getText().toString().trim();
            String measure = editMeasure.getText().toString().trim();

            if (!ingredient.isEmpty()) {
                if (hasIngredients) ingredientsJson.append(",");
                ingredientsJson.append("{\"ingredient\":\"").append(ingredient)
                    .append("\",\"measure\":\"").append(measure).append("\"}");
                hasIngredients = true;
            }
        }
        ingredientsJson.append("]");

        if (!hasIngredients) {
            Toast.makeText(this, "Tambahkan minimal satu bahan", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnSubmitRecipe.setEnabled(false);

        // Prepare multipart request
        RequestBody namePart = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody descriptionPart = RequestBody.create(MediaType.parse("text/plain"), description);
        RequestBody categoryPart = RequestBody.create(MediaType.parse("text/plain"), category);
        RequestBody areaPart = RequestBody.create(MediaType.parse("text/plain"), area);
        RequestBody youtubePart = RequestBody.create(MediaType.parse("text/plain"), youtubeUrl);
        RequestBody instructionsPart = RequestBody.create(MediaType.parse("text/plain"), instructions);
        RequestBody ingredientsPart = RequestBody.create(MediaType.parse("text/plain"), ingredientsJson.toString());

        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            try {
                File imageFile = getCompressedImageFile(selectedImageUri);
                RequestBody imageBody = RequestBody.create(MediaType.parse("image/jpeg"), imageFile);
                imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), imageBody);
            } catch (IOException e) {
                Toast.makeText(this, "Gagal memproses gambar", Toast.LENGTH_SHORT).show();
            }
        }


        // Make API call
        RecipeMultipartService service = RetrofitClient.getRetrofitInstance()
            .create(RecipeMultipartService.class);

        Call<ResponseBody> call;
        
        if (editRecipeId != -1) {
            // Update Mode
            RequestBody recipeIdPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(editRecipeId));
            call = service.updateRecipeWithImage(
                authToken,
                recipeIdPart,
                namePart,
                descriptionPart,
                categoryPart,
                areaPart,
                instructionsPart,
                youtubePart,
                ingredientsPart,
                imagePart
            );
        } else {
            // New Submission Mode
            call = service.submitRecipeWithImage(
                authToken,
                namePart,
                descriptionPart,
                categoryPart,
                areaPart,
                instructionsPart,
                youtubePart,
                ingredientsPart,
                imagePart
            );
        }
        
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmitRecipe.setEnabled(true);

                if (response.isSuccessful()) {
                    String title = (editRecipeId != -1) ? "Berhasil Diperbaiki!" : "Berhasil Diajukan!";
                    String msg = (editRecipeId != -1) 
                        ? "Resep Anda berhasil diperbaiki dan akan ditinjau ulang oleh Admin."
                        : "Resep Anda akan ditinjau terlebih dahulu oleh Admin kami, silahkan lihat status pada halaman Resep Saya.";
                        
                    new com.google.android.material.dialog.MaterialAlertDialogBuilder(SubmitRecipeActivity.this)
                        .setTitle(title)
                        .setMessage(msg)
                        .setPositiveButton("Siap, Mengerti", (dialog, which) -> {
                            dialog.dismiss();
                            finish();
                        })
                        .setCancelable(false)
                        .setIcon(android.R.drawable.ic_dialog_info) 
                        .show();
                } else {
                    Toast.makeText(SubmitRecipeActivity.this, 
                        "Gagal mengirim data. Coba lagi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSubmitRecipe.setEnabled(true);
                Toast.makeText(SubmitRecipeActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File getCompressedImageFile(Uri imageUri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(imageUri);
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
        inputStream.close();

        // Compress image
        int maxWidth = 800;
        int maxHeight = 800;
        float scale = Math.min(
            (float) maxWidth / bitmap.getWidth(),
            (float) maxHeight / bitmap.getHeight()
        );
        int newWidth = Math.round(bitmap.getWidth() * scale);
        int newHeight = Math.round(bitmap.getHeight() * scale);
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);

        File cacheDir = getCacheDir();
        File imageFile = new File(cacheDir, "recipe_image_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream fos = new FileOutputStream(imageFile);
        resized.compress(Bitmap.CompressFormat.JPEG, 80, fos);
        fos.flush();
        fos.close();

        return imageFile;
    }

    private void showGuidanceDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Panduan Pengajuan Resep")
            .setMessage("Tips agar resepmu disetujui:\n\n" +
                    "1. Foto Resep: Gunakan foto asli masakanmu dengan pencahayaan yang terang dan jelas (Landscape).\n\n" +
                    "2. Asal Resep: Isi dengan nama negara atau daerah (Contoh: Indonesia, Jakarta, Brazil).\n\n" +
                    "3. Bahan-bahan: Tulis bahan secara detail (Contoh: '250gr Tepung Terigu', bukan 'Tepung').\n\n" +
                    "4. Langkah Memasak: Jelaskan langkah demi langkah dengan urut dan mudah diikuti.\n\n" +
                    "Resep yang bagus akan menjadi Resep Pilihan!")
            .setPositiveButton("Siap, Mengerti!", (dialog, which) -> dialog.dismiss())
            .setIcon(android.R.drawable.ic_menu_info_details)
            .show();
    }

    /**
     * Inner interface untuk Multipart upload
     */
    interface RecipeMultipartService {
        @Multipart
        @POST("api/recipe/submit.php")
        Call<ResponseBody> submitRecipeWithImage(
            @Header("Authorization") String token,
            @Part("name") RequestBody name,
            @Part("description") RequestBody description,
            @Part("category") RequestBody category,
            @Part("area") RequestBody area,
            @Part("instructions") RequestBody instructions,
            @Part("youtube_url") RequestBody youtubeUrl,
            @Part("ingredients") RequestBody ingredients,
            @Part MultipartBody.Part image
        );

        @Multipart
        @POST("api/recipe/update.php")
        Call<ResponseBody> updateRecipeWithImage(
            @Header("Authorization") String token,
            @Part("recipe_id") RequestBody recipeId,
            @Part("name") RequestBody name,
            @Part("description") RequestBody description,
            @Part("category") RequestBody category,
            @Part("area") RequestBody area,
            @Part("instructions") RequestBody instructions,
            @Part("youtube_url") RequestBody youtubeUrl,
            @Part("ingredients") RequestBody ingredients,
            @Part MultipartBody.Part image
        );
    }
}

