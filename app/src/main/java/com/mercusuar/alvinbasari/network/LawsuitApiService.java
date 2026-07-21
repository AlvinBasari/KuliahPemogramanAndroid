package com.mercusuar.alvinbasari.network;

import com.mercusuar.alvinbasari.lawsuit.data.HistoryResponse;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitRequest;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitResponse;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse;
import com.mercusuar.alvinbasari.lawsuit.data.CourtsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Header; // ADDED THIS IMPORT

public interface LawsuitApiService {

    @POST("api/lawsuit/create.php")
    Call<LawsuitResponse> createLawsuit(@Body LawsuitRequest request);

    @GET("api/lawsuit/history.php")
    Call<HistoryResponse> getLawsuitHistory(@Header("Authorization") String token);

    @GET("api/lawsuit/status.php")
    Call<LawsuitStatusResponse> getLawsuitStatus(@Header("Authorization") String token);

    @GET("api/courts/list.php")
    Call<CourtsResponse> getCourts();
}
