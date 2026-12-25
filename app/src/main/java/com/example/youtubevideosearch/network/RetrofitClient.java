package com.example.youtubevideosearch.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Singleton that builds and provides the Retrofit API service. */
public final class RetrofitClient {

    private static final String BASE_URL = "https://www.googleapis.com/";
    private static YouTubeApiService apiService;

    private RetrofitClient() {
        // Utility class: no instances.
    }

    public static YouTubeApiService getApiService() {
        if (apiService == null) {
            // Reasonable timeouts so a bad connection fails with a clear message.
            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(YouTubeApiService.class);
        }
        return apiService;
    }
}
