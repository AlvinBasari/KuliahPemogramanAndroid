package com.mercusuar.alvinbasari;

import com.mercusuar.alvinbasari.R;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView; // Import ImageView
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mercusuar.alvinbasari.network.AuthApiService;
import com.mercusuar.alvinbasari.network.LoginRequest;
import com.mercusuar.alvinbasari.network.AuthResponse;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.util.SessionManager; // Import SessionManager

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.firebase.messaging.FirebaseMessaging;
import com.mercusuar.alvinbasari.network.RecipeApiService; // For token update

public class LoginActivity extends AppCompatActivity {
    //variable
    View b1, b2; 
    EditText ed1, ed2;
    TextView tx1;
    android.widget.ProgressBar progressBar; // Added Loading Indicator
    int counter = 3;
    private SessionManager sessionManager; // Add SessionManager instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(getApplicationContext()); // Initialize SessionManager

        b1 = findViewById(R.id.button);
        ed1 = (EditText) findViewById(R.id.txtusername); 
        ed2 = (EditText) findViewById(R.id.txtpass);     
        b2 = findViewById(R.id.button2);
        tx1 = (TextView) findViewById(R.id.textView3);   
        tx1.setVisibility(View.GONE);
        
        // Manual password toggle removed - handled by TextInputLayout

        progressBar = findViewById(R.id.progressBar);

        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = ed1.getText().toString();
                String password = ed2.getText().toString();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Username dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Show loading
                progressBar.setVisibility(View.VISIBLE);
                b1.setEnabled(false); // Disable button to prevent double click

                LoginRequest loginRequest = new LoginRequest(username, password);
                AuthApiService apiService = RetrofitClient.getAuthApiService();

                Call<AuthResponse> call = apiService.login(loginRequest);
                call.enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        b1.setEnabled(true);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            AuthResponse loginResponse = response.body();
                            if ("success".equals(loginResponse.getStatus()) && loginResponse.getToken() != null) {
                                // Save the token
                                sessionManager.saveAuthToken(loginResponse.getToken());
                                // Save user ID
                                // Save user ID
                                if (loginResponse.getUserId() != null) {
                                    sessionManager.saveUserId(loginResponse.getUserId());
                                }
                                
                                // Save User Details (Name & Email)
                                String name = loginResponse.getUsername() != null ? loginResponse.getUsername() : "User";
                                String email = loginResponse.getEmail() != null ? loginResponse.getEmail() : "user@example.com";
                                sessionManager.saveUserDetails(name, email);

                                // Update FCM Token
                                if (loginResponse.getUserId() != null) {
                                    updateFcmToken(String.valueOf(loginResponse.getUserId()), "Bearer " + loginResponse.getToken());
                                }

                                Toast.makeText(getApplicationContext(), loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                                // Arahkan ke MenuProgram setelah login berhasil
                                Intent intent = new Intent(LoginActivity.this, MenuProgram.class);
                                startActivity(intent);
                                finish(); // Tutup activity login agar tidak bisa kembali
                            } else {
                                // Login gagal dari server
                                handleLoginFailure(loginResponse.getMessage());
                            }
                        } else {
                            // Respons tidak berhasil atau body kosong
                            handleLoginFailure("Gagal menghubungi server. Kode: " + response.code());
                        }
                    }

                    private void updateFcmToken(String userId, String authToken) {
                        FirebaseMessaging.getInstance().getToken()
                            .addOnCompleteListener(task -> {
                                if (!task.isSuccessful()) {
                                    android.util.Log.w("FCM_UPDATE", "Fetching FCM registration token failed", task.getException());
                                    return;
                                }
                                String token = task.getResult();
                                RecipeApiService recipeService = RetrofitClient.getRecipeApiService();
                                recipeService.updateFcmToken(authToken, userId, token).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                         if (response.isSuccessful()) {
                                             android.util.Log.d("FCM_UPDATE", "Token updated from LoginActivity");
                                         } else {
                                             android.util.Log.e("FCM_UPDATE", "Failed to update token from Login: " + response.code());
                                         }
                                    }
                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {
                                         android.util.Log.e("FCM_UPDATE", "Error updating token from Login", t);
                                    }
                                });
                            });
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        b1.setEnabled(true);
                        // Kesalahan jaringan atau lainnya
                        handleLoginFailure("Terjadi kesalahan jaringan: " + t.getMessage());
                    }
                });
            }
        });

        b2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        TextView tvRegisterLink = findViewById(R.id.tvRegisterLink);
        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgotPasswordDialog();
            }
        });
    }

    private void showForgotPasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        // Inflate custom layout
        android.view.LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_forgot_password, null);
        builder.setView(dialogView);

        // Create the dialog (without default buttons since we have them in layout)
        final android.app.AlertDialog dialog = builder.create();
        
        // Transparent background needed for CardView corners to show properly
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        // Init views
        final com.google.android.material.textfield.TextInputEditText etEmail = dialogView.findViewById(R.id.etEmailForgot);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelForgot);
        Button btnSend = dialogView.findViewById(R.id.btnSendForgot);

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                if (!email.isEmpty()) {
                    performForgotPassword(email);
                    dialog.dismiss();
                } else {
                    Toast.makeText(LoginActivity.this, "Email tidak boleh kosong", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void performForgotPassword(String email) {
        progressBar.setVisibility(View.VISIBLE);
        
        com.mercusuar.alvinbasari.network.ForgotPasswordRequest request = new com.mercusuar.alvinbasari.network.ForgotPasswordRequest(email);
        AuthApiService apiService = RetrofitClient.getAuthApiService();
        
        Call<AuthResponse> call = apiService.forgotPassword(request);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    Toast.makeText(LoginActivity.this, authResponse.getMessage(), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Gagal mengirim permintaan reset password.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleLoginFailure(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        tx1.setVisibility(View.VISIBLE);
        tx1.setBackgroundColor(Color.RED);
        counter--;
        tx1.setText("Kesempatan mencoba: " + Integer.toString(counter));

        if (counter == 0) {
            b1.setEnabled(false);
        }
    }
}