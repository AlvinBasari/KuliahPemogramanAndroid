package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mercusuar.alvinbasari.fragments.ContactFragment;
import com.mercusuar.alvinbasari.fragments.HomeFragment;
import com.mercusuar.alvinbasari.fragments.ProfileFragment;

public class MenuProgram extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_program);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup Custom Bottom Navigation
        com.mercusuar.alvinbasari.custom.CurvedBottomNavigationView bottomNav = findViewById(R.id.customBottomNav);

        // Add items manually
        int[] icons = {
            R.drawable.ic_contact,
            R.drawable.ic_home_nav,
            R.drawable.ic_account
        };
        String[] titles = {"Contact", "Home", "Profile"}; 
        
        bottomNav.addItems(icons, titles);

        // Set listener
        bottomNav.setOnItemSelectedListener(index -> {
            Fragment fragment = null;
            if (index == 0) { // Contact
                fragment = new ContactFragment();
            } else if (index == 1) { // Home
                fragment = new HomeFragment();
            } else if (index == 2) { // Profile
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
            }
        });

        // Load Home Fragment by default
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            bottomNav.setSelectedItem(1); // Select Home (index 1)
        }
        
        // Request Notification Permission and Sync Token
        checkNotificationPermission();
        syncFcmToken();
    }
    
    private void checkNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) 
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void syncFcmToken() {
        com.mercusuar.alvinbasari.util.SessionManager sessionManager = new com.mercusuar.alvinbasari.util.SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        android.util.Log.w("FCM_UPDATE", "Fetching FCM registration token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    String userId = String.valueOf(sessionManager.getUserId());
                    String authToken = "Bearer " + sessionManager.getAuthToken();
                    
                    com.mercusuar.alvinbasari.network.RecipeApiService apiService = 
                        com.mercusuar.alvinbasari.network.RetrofitClient.getRecipeApiService();
                        
                    apiService.updateFcmToken(authToken, userId, token).enqueue(new retrofit2.Callback<Void>() {
                        @Override
                        public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                             if (response.isSuccessful()) {
                                 android.util.Log.d("FCM_UPDATE", "Token updated from MenuProgram");
                             } else {
                                 android.util.Log.e("FCM_UPDATE", "Failed to update token from MenuProgram: " + response.code());
                             }
                        }
                        @Override
                        public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                             android.util.Log.e("FCM_UPDATE", "Error updating token from MenuProgram", t);
                        }
                    });
                });
        }
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}


        