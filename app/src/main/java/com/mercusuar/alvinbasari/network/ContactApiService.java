package com.mercusuar.alvinbasari.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ContactApiService {
    @GET("api/get_topics.php")
    Call<TopicResponse> getTopics();

    @POST("api/contact_send.php")
    Call<ApiResponse> sendMessage(
        @Header("Authorization") String token,
        @Body ContactRequest body
    );
}
