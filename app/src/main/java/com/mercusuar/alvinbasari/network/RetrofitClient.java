package com.mercusuar.alvinbasari.network;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static Retrofit retrofit;

    // GANTI DENGAN URL SERVER PHP ANDA
    public static final String BASE_URL = "https://catatsaku.my.id/";
   //public static final String BASE_URL = "http://10.0.2.2/website_admin/";
    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // Logging Interceptor
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // User-Agent Interceptor
            Interceptor userAgentInterceptor = new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request originalRequest = chain.request();
                    Request requestWithUserAgent = originalRequest.newBuilder()
                            .header("User-Agent", "Mozilla/5.0 (Linux; Android 10; SM-G975F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/80.0.3987.149 Mobile Safari/537.36")
                            .build();
                    return chain.proceed(requestWithUserAgent);
                }
            };

            // Create a custom OkHttpClient
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(userAgentInterceptor) // Add User-Agent interceptor first
                    .addInterceptor(loggingInterceptor)   // Then logging interceptor
                    .build();

            // Build Retrofit with the custom client
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static AuthApiService getAuthApiService() {
        return getRetrofitInstance().create(AuthApiService.class);
    }

    public static LawsuitApiService getLawsuitApiService() {
        return getRetrofitInstance().create(LawsuitApiService.class);
    }

    public static RecipeApiService getRecipeApiService() {
        return getRetrofitInstance().create(RecipeApiService.class);
    }

    public static ProfileApiService getProfileApiService() {
        return getRetrofitInstance().create(ProfileApiService.class);
    }

    public static ContactApiService getContactApiService() {
        return getRetrofitInstance().create(ContactApiService.class);
    }
}

