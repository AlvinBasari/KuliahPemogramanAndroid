package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.recipe.FavoriteResponse;
import com.mercusuar.alvinbasari.recipe.RecipeResponse;
import com.mercusuar.alvinbasari.util.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE = "extra_recipe";

    private ImageView imageViewDetailThumb;
    private TextView textViewDetailMealName;
    private TextView textViewDetailCategoryArea;
    private TextView textViewDescription;
    private android.view.View cardDescription;
    private android.widget.LinearLayout llIngredientsContainer;
    private android.widget.LinearLayout llInstructionsContainer;
    // Updated: using ImageButton for header action
    private ImageButton btnFavorite;
    private ImageButton btnBack;
    private MaterialButton btnYoutube;

    private RecipeApiService recipeApiService;
    private String authToken;
    private RecipeResponse.Recipe currentRecipe;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Hide default ActionBar since we use custom header
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get auth token using SessionManager
        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getAuthToken();
        authToken = (token != null) ? "Bearer " + token : "";
        recipeApiService = RetrofitClient.getRecipeApiService();

        setupViews();

        currentRecipe = (RecipeResponse.Recipe) getIntent().getSerializableExtra(EXTRA_RECIPE);

        if (currentRecipe != null) {
            // Display partial data immediately
            displayRecipeDetails(currentRecipe);
            checkFavoriteStatus();
            setupListeners();
            
            // Fetch full details (Ingredients/Measures) from API
            fetchRecipeDetail(currentRecipe.getIdMeal());
        } else {
            Toast.makeText(this, "Gagal memuat detail resep.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void fetchRecipeDetail(String recipeIdStr) {
        try {
            int recipeId = Integer.parseInt(recipeIdStr);
            recipeApiService.getRecipeDetail(authToken, recipeId).enqueue(new Callback<RecipeResponse>() {
                @Override
                public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                    if (isFinishing() || isDestroyed()) return;
                    if (response.isSuccessful() && response.body() != null) {
                        RecipeResponse.Recipe fullRecipe = response.body().getMeal();
                        if (fullRecipe != null) {
                            // Update currentRecipe with full data
                            currentRecipe = fullRecipe;
                            // Refresh UI with new data (ingredients)
                            displayRecipeDetails(currentRecipe);
                        }
                    }
                }

                @Override
                public void onFailure(Call<RecipeResponse> call, Throwable t) {
                    // Fail silently, just keep showing what we have from Intent
                    // Toast.makeText(RecipeDetailActivity.this, "Gagal memuat detail lengkap", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private void setupViews() {
        imageViewDetailThumb = findViewById(R.id.imageViewDetailThumb);
        textViewDetailMealName = findViewById(R.id.textViewDetailMealName);
        textViewDetailCategoryArea = findViewById(R.id.textViewDetailCategoryArea);
        textViewDescription = findViewById(R.id.textViewDescription);
        cardDescription = findViewById(R.id.cardDescription);
        llIngredientsContainer = findViewById(R.id.llIngredientsContainer);
        llInstructionsContainer = findViewById(R.id.llInstructionsContainer);

        btnFavorite = findViewById(R.id.btnFavorite);
        btnBack = findViewById(R.id.btnBack);
        btnYoutube = findViewById(R.id.btnYoutube);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());

        btnFavorite.setOnClickListener(v -> toggleFavorite());

        btnYoutube.setOnClickListener(v -> {
            if (currentRecipe != null && currentRecipe.getStrYoutube() != null && !currentRecipe.getStrYoutube().isEmpty()) {
                String videoId = extractYoutubeId(currentRecipe.getStrYoutube());
                if (videoId != null) {
                    showVideoBottomSheet(videoId);
                } else {
                    // Fallback to external if ID parsing fails
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentRecipe.getStrYoutube()));
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this, "Tidak dapat membuka link YouTube", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Info")
                        .setMessage("Tutorial YT belum tersedia")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private String extractYoutubeId(String url) {
        String videoId = null;
        if (url != null && !url.trim().isEmpty()) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "(?<=watch\\?v=|/videos/|embed/|youtu.be/|/v/|/e/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%\u200C\u200B2F|youtu.be%2F|%2Fv%2F)[^#&?\\n]*"
            );
            java.util.regex.Matcher matcher = pattern.matcher(url);
            if (matcher.find()) {
                videoId = matcher.group();
            }
        }
        return videoId;
    }

    private void showVideoBottomSheet(String videoId) {
        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog = 
            new com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        
        android.view.View sheetView = getLayoutInflater().inflate(R.layout.layout_youtube_bottom_sheet, null);
        bottomSheetDialog.setContentView(sheetView);

        android.webkit.WebView webView = sheetView.findViewById(R.id.webViewYoutube);
        android.widget.Button btnClose = sheetView.findViewById(R.id.btnCloseSheet);
        android.widget.Button btnExternal = sheetView.findViewById(R.id.btnOpenYoutubeExternal);

        // Configure WebView for YouTube
        android.webkit.CookieManager cookieManager = android.webkit.CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);
        
        android.webkit.WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);
        webSettings.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        webSettings.setAllowContentAccess(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        
        // Use Chrome Mobile User Agent (NOT desktop, NOT wv)
        webSettings.setUserAgentString("Mozilla/5.0 (Linux; Android 12; Pixel 6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        
        // Load mobile YouTube watch page directly (bypasses embed restrictions)
        String watchUrl = "https://m.youtube.com/watch?v=" + videoId;
        
        webView.setWebViewClient(new android.webkit.WebViewClient());
        webView.setWebChromeClient(new android.webkit.WebChromeClient());
        webView.loadUrl(watchUrl);

        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        
        // External Button Logic
        btnExternal.setOnClickListener(v -> {
            try {
               Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + videoId));
               startActivity(intent);
               bottomSheetDialog.dismiss();
            } catch (Exception e) {
               Toast.makeText(this, "Tidak dapat membuka YouTube App", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Stop video when dismissed
        bottomSheetDialog.setOnDismissListener(dialog -> webView.destroy());

        bottomSheetDialog.show();
    }

    private void toggleFavorite() {
        if (currentRecipe == null) return;

        int recipeId = Integer.parseInt(currentRecipe.getIdMeal());
        
        if (isFavorite) {
            // Remove from favorites
            recipeApiService.removeFromFavorite(authToken, recipeId).enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        isFavorite = false;
                        updateFavoriteIcon();
                        Toast.makeText(RecipeDetailActivity.this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(RecipeDetailActivity.this, "Gagal menghapus favorit", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add to favorites
            recipeApiService.addToFavorite(authToken, recipeId).enqueue(new Callback<FavoriteResponse>() {
                @Override
                public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        isFavorite = true;
                        updateFavoriteIcon();
                        Toast.makeText(RecipeDetailActivity.this, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                    Toast.makeText(RecipeDetailActivity.this, "Gagal menambahkan favorit", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void checkFavoriteStatus() {
        if (currentRecipe == null) return;

        int recipeId = Integer.parseInt(currentRecipe.getIdMeal());
        recipeApiService.checkFavorite(authToken, recipeId).enqueue(new Callback<FavoriteResponse>() {
            @Override
            public void onResponse(Call<FavoriteResponse> call, Response<FavoriteResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    isFavorite = response.body().isFavorite();
                    updateFavoriteIcon();
                }
            }

            @Override
            public void onFailure(Call<FavoriteResponse> call, Throwable t) {
                // Ignore
            }
        });
    }

    private void updateFavoriteIcon() {
        if (isFavorite) {
            // Favorite: Star icon (from system resources, matching RecipeMenu)
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            btnFavorite.setColorFilter(null); // Clear any tint to show original star color
        } else {
            // Not Favorite: Love/Heart icon
            btnFavorite.setImageResource(R.drawable.ic_like);
            // Ensure it's black as per design
            btnFavorite.setColorFilter(getResources().getColor(R.color.black));
        }
    }

    private void displayRecipeDetails(RecipeResponse.Recipe recipe) {
        if (isFinishing() || isDestroyed()) return;

        // Load image using Glide
        String imageUrl = recipe.getStrMealThumb();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (!imageUrl.startsWith("http")) {
                // If relative path, prepend base URL domain
                // Logic: Backend returns /website_admin/uploads/...
                // BASE_URL is http://10.0.2.2/website_admin/
                // We need http://10.0.2.2 + imageUrl
                
                String baseUrl = com.mercusuar.alvinbasari.network.RetrofitClient.BASE_URL; // http://10.0.2.2/website_admin/
                
                // Remove trailing slash from base and leading slash from image to be safe?
                // Actually, if image starts with /website_admin, we should just prepend the host.
                
                try {
                    java.net.URI uri = new java.net.URI(baseUrl);
                    String domain = uri.getScheme() + "://" + uri.getAuthority(); // http://10.0.2.2
                    imageUrl = domain + imageUrl;
                } catch (Exception e) {
                   // Fallback: simple concatenation if URI parsing fails (unlikely for valid base url)
                   if (baseUrl.endsWith("/") && imageUrl.startsWith("/")) {
                       imageUrl = baseUrl + imageUrl.substring(1);
                   } else {
                       imageUrl = baseUrl + imageUrl;
                   }
                }
            }

            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_dialog_alert)
                    .into(imageViewDetailThumb);
        }

        textViewDetailMealName.setText(recipe.getStrMeal());
        textViewDetailCategoryArea.setText(String.format("%s • %s", recipe.getStrCategory(), recipe.getStrArea()));
        
        // Set description (show or hide card based on availability)
        String description = recipe.getStrDescription();
        if (description != null && !description.isEmpty()) {
            textViewDescription.setText(description);
            cardDescription.setVisibility(android.view.View.VISIBLE);
        } else {
            cardDescription.setVisibility(android.view.View.GONE);
        }

        // --- Build Ingredients List (Dynamic Inflation) ---
        llIngredientsContainer.removeAllViews(); // Clear previous
        
        List<String> ingredients = recipe.getIngredients();
        List<String> measures = recipe.getMeasures();
        
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);

        boolean hasIngredients = false;
        if (ingredients != null && !ingredients.isEmpty()) {
            for (int i = 0; i < ingredients.size(); i++) {
                if (ingredients.get(i) != null && !ingredients.get(i).trim().isEmpty()) {
                    hasIngredients = true;
                    android.view.View view = inflater.inflate(R.layout.item_ingredient, llIngredientsContainer, false);
                    TextView tvIngredient = view.findViewById(R.id.tvIngredient);
                    
                    String text = ingredients.get(i);
                    if (measures != null && i < measures.size() && measures.get(i) != null && !measures.get(i).trim().isEmpty()) {
                        text += " (" + measures.get(i) + ")";
                    }
                    tvIngredient.setText(text);
                    llIngredientsContainer.addView(view);
                }
            }
        }
        
        if (!hasIngredients) {
            TextView emptyView = new TextView(this);
            emptyView.setText("- Tidak ada data bahan -");
            emptyView.setTextColor(getResources().getColor(R.color.textSecondary));
            llIngredientsContainer.addView(emptyView);
        }

        // --- Build Instructions List (Dynamic Inflation) ---
        llInstructionsContainer.removeAllViews();
        
        String instructions = recipe.getStrInstructions();
        if (instructions != null && !instructions.isEmpty()) {
            // Split by newlines or periods followed by space to create steps? 
            // Often API returns one big block. Let's try splitting by new line first.
            // If just one block, show as step 1.
            String[] steps = instructions.split("\\r?\\n");
            
            int stepCount = 0;
            for (String step : steps) {
                if (step.trim().isEmpty()) continue;
                
                // Further split if multiple steps are in one line not separated by newline but by "STEP"?
                // For now simply use lines.
                
                // Filter out empty lines or short junk
                if (step.trim().length() < 3) continue;

                stepCount++;
                android.view.View view = inflater.inflate(R.layout.item_instruction, llInstructionsContainer, false);
                TextView tvStepTitle = view.findViewById(R.id.tvInstructionStep);
                TextView tvText = view.findViewById(R.id.tvInstructionText);
                
                tvStepTitle.setText("Langkah " + stepCount);
                
                // Regex to remove leading numbers (e.g., "1. ", "1)", "Step 1")
                // Matches start of string, optional digits, optional dots/parens/spaces
                String cleanStep = step.trim().replaceAll("^(\\d+[.)]?\\s*|Step\\s+\\d+[:.]?\\s*)", "");
                
                // Capitalize first letter of valid text
                if (cleanStep.length() > 0) {
                    cleanStep = cleanStep.substring(0, 1).toUpperCase() + cleanStep.substring(1);
                }
                
                tvText.setText(cleanStep);
                
                llInstructionsContainer.addView(view);
            }
            
            if (stepCount == 0) {
                 // Fallback if split failed or empty
                 android.view.View view = inflater.inflate(R.layout.item_instruction, llInstructionsContainer, false);
                 TextView tvStepTitle = view.findViewById(R.id.tvInstructionStep);
                 TextView tvText = view.findViewById(R.id.tvInstructionText);
                 tvStepTitle.setText("Langkah 1");
                 tvText.setText(instructions);
                 llInstructionsContainer.addView(view);
            }

        } else {
             TextView emptyView = new TextView(this);
             emptyView.setText("- Tidak ada instruksi -");
             emptyView.setTextColor(getResources().getColor(R.color.textSecondary));
             llInstructionsContainer.addView(emptyView);
        }
    }
}
