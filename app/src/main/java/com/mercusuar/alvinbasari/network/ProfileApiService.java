package com.mercusuar.alvinbasari.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ProfileApiService {
    // 1. Update Profile
    @POST("api/update_profile.php")
    Call<BaseResponse> updateProfile(
        @Header("Authorization") String token,
        @Body UpdateProfileRequest body
    );

    // 2. Change Password
    @POST("api/change_password.php")
    Call<BaseResponse> changePassword(
        @Header("Authorization") String token,
        @Body ChangePasswordRequest body
    );

    // 3. Delete Account
    @POST("api/delete_account.php")
    Call<BaseResponse> deleteAccount(
        @Header("Authorization") String token,
        @Body DeleteAccountRequest body
    );
}
