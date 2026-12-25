package com.example.youtubevideosearch.network;

import com.example.youtubevideosearch.models.YouTubeSearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit declaration of the YouTube Data API v3 search endpoint.
 * All calls are asynchronous when enqueue() is used by MainActivity.
 */
public interface YouTubeApiService {

    @GET("youtube/v3/search")
    Call<YouTubeSearchResponse> searchVideos(
            @Query("part") String part,
            @Query("type") String type,
            @Query("q") String query,
            @Query("maxResults") int maxResults,
            @Query("order") String order,
            @Query("videoDuration") String videoDuration,
            @Query("key") String apiKey
    );
}
