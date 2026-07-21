package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType; // Import InputType
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView; // Import ImageView
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mercusuar.alvinbasari.R; // Explicit R import
import com.mercusuar.alvinbasari.network.AuthApiService;
import com.mercusuar.alvinbasari.network.AuthResponse;
import com.mercusuar.alvinbasari.network.RegisterRequest;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.txtUsernameRegister);
        etEmail = findViewById(R.id.txtEmailRegister);
        etPassword = findViewById(R.id.txtPasswordRegister);
        etConfirmPassword = findViewById(R.id.txtConfirmPasswordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        // Manual password toggle removed - handled by TextInputLayout

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegistration();
            }
        });

        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Kembali ke LoginActivity
                finish();
            }
        });
    }

    private void performRegistration() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.endsWith("@gmail.com")) {
            Toast.makeText(this, "Email harus menggunakan domain @gmail.com", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Konfirmasi password tidak sesuai", Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);
        Toast.makeText(this, "Mendaftarkan...", Toast.LENGTH_SHORT).show();

        RegisterRequest registerRequest = new RegisterRequest(username, email, password);
        AuthApiService apiService = RetrofitClient.getAuthApiService();

        Call<AuthResponse> call = apiService.register(registerRequest);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnRegister.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    Toast.makeText(RegisterActivity.this, authResponse.getMessage(), Toast.LENGTH_LONG).show();
                    if ("success".equals(authResponse.getStatus())) {
                        // Jika registrasi berhasil, tutup activity ini dan kembali ke login
                        finish();
                    }
                } else {
                    // Tangani error dari server (misal: username sudah ada)
                    String errorMessage = "Registrasi gagal. Coba lagi.";
                    if (response.errorBody() != null) {
                        try {
                            // Coba parse pesan error dari body JSON
                            // Ini mungkin perlu disesuaikan tergantung format error dari PHP Anda
                            errorMessage = response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(RegisterActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                // Tangani error jaringan
                Toast.makeText(RegisterActivity.this, "Gagal terhubung ke server: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
