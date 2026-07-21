package com.mercusuar.alvinbasari.fragments;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mercusuar.alvinbasari.LoginActivity;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.util.SessionManager;
import com.mercusuar.alvinbasari.network.BaseResponse;
import com.mercusuar.alvinbasari.network.ChangePasswordRequest;
import com.mercusuar.alvinbasari.network.DeleteAccountRequest;
import com.mercusuar.alvinbasari.network.ProfileApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.network.UpdateProfileRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.net.Uri;

public class ProfileFragment extends Fragment {

    private SessionManager sessionManager;
    private TextView tvUsername, tvEmail;
    // Replace with your actual server IP or domain if different
    private static final String PRIVACY_POLICY_URL = "http://10.0.2.2/website_admin/privacy_policy.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize SessionManager
        sessionManager = new SessionManager(requireContext());

        // Bind Views
        tvUsername = view.findViewById(R.id.tv_username);
        tvEmail = view.findViewById(R.id.tv_email);
        
        View btnLogout = view.findViewById(R.id.btn_logout);
        View actionEditProfile = view.findViewById(R.id.action_edit_profile);
        View actionChangePassword = view.findViewById(R.id.action_change_password);
        View actionPrivacyPolicy = view.findViewById(R.id.action_privacy_policy);
        View actionDeleteAccount = view.findViewById(R.id.action_delete_account);

        // Load Data
        loadUserData();

        // Listeners
        btnLogout.setOnClickListener(v -> logout());
        actionEditProfile.setOnClickListener(v -> showEditProfileDialog());
        actionChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        actionPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicy());
        actionDeleteAccount.setOnClickListener(v -> showDeleteAccountConfirmation());

        return view;
    }

    private void loadUserData() {
        tvUsername.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_profile, null);

        EditText etName = dialogView.findViewById(R.id.et_name);
        EditText etEmail = dialogView.findViewById(R.id.et_email);

        etName.setText(sessionManager.getUserName());
        etEmail.setText(sessionManager.getUserEmail());

        builder.setView(dialogView)
                .setPositiveButton("Simpan", (dialog, id) -> {
                    String newName = etName.getText().toString().trim();
                    String newEmail = etEmail.getText().toString().trim();

                    if (newName.isEmpty() || newEmail.isEmpty()) {
                        Toast.makeText(requireContext(), "Nama dan Email tidak boleh kosong", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Call API
                    String token = "Bearer " + sessionManager.getAuthToken();
                    UpdateProfileRequest request = new UpdateProfileRequest(newName, newEmail);

                    RetrofitClient.getProfileApiService().updateProfile(token, request).enqueue(new Callback<BaseResponse>() {
                        @Override
                        public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                if (response.body().isSuccess()) {
                                    sessionManager.saveUserDetails(newName, newEmail);
                                    loadUserData();
                                    Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(requireContext(), "Gagal memperbarui profil: " + response.message(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BaseResponse> call, Throwable t) {
                            Toast.makeText(requireContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Batal", (dialog, id) -> dialog.dismiss());
        
        builder.create().show();
    }
    
    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_change_password, null);
        
        EditText etCurrentPassword = dialogView.findViewById(R.id.et_old_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);

        builder.setView(dialogView)
                .setPositiveButton("Simpan", (dialog, id) -> {
                    String currentPassword = etCurrentPassword.getText().toString().trim();
                    String newPassword = etNewPassword.getText().toString().trim();

                    if (currentPassword.isEmpty() || newPassword.isEmpty()) {
                        Toast.makeText(requireContext(), "Password tidak boleh kosong", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String token = "Bearer " + sessionManager.getAuthToken();
                    ChangePasswordRequest request = new ChangePasswordRequest(currentPassword, newPassword);

                    RetrofitClient.getProfileApiService().changePassword(token, request).enqueue(new Callback<BaseResponse>() {
                        @Override
                        public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(requireContext(), "Gagal mengganti password", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BaseResponse> call, Throwable t) {
                            Toast.makeText(requireContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Batal", (dialog, id) -> dialog.dismiss());
                
        builder.create().show();
    }

    private void showPrivacyPolicy() {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL));
        startActivity(browserIntent);
    }
    
    private void showDeleteAccountConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Akun")
                .setMessage("Apakah Anda yakin ingin menghapus akun? Tindakan ini tidak dapat dibatalkan dan semua data Anda akan hilang.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    String token = "Bearer " + sessionManager.getAuthToken();
                    // Passing empty string as password for now since dialog doesn't ask for it yet, 
                     // but the Request model supports it.
                    DeleteAccountRequest request = new DeleteAccountRequest(""); 

                    RetrofitClient.getProfileApiService().deleteAccount(token, request).enqueue(new Callback<BaseResponse>() {
                        @Override
                        public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                logout(); // Logout after deletion
                            } else {
                                Toast.makeText(requireContext(), "Gagal menghapus akun", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BaseResponse> call, Throwable t) {
                            Toast.makeText(requireContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void logout() {
        sessionManager.clearSession();
        Toast.makeText(getActivity(), "Berhasil Logout", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
