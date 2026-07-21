package com.mercusuar.alvinbasari.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {
    @POST("api/login.php")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/register.php")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/forgot_password.php")
    Call<AuthResponse> forgotPassword(@Body ForgotPasswordRequest request);
}
