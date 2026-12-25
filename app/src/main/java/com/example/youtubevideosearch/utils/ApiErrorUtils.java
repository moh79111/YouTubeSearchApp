package com.example.youtubevideosearch.utils;

import android.content.Context;

import com.example.youtubevideosearch.R;
import com.example.youtubevideosearch.models.YouTubeErrorResponse;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Locale;

import okhttp3.ResponseBody;

/** Translates YouTube API error responses into clear, user-friendly messages. */
public final class ApiErrorUtils {

    private static final Gson GSON = new Gson();

    private ApiErrorUtils() {
        // Utility class: no instances.
    }

    public static String getUserFriendlyMessage(Context context, int httpCode, ResponseBody errorBody) {
        YouTubeErrorResponse parsedError = parseErrorBody(errorBody);
        String reason = getFirstReason(parsedError);
        String apiMessage = getApiMessage(parsedError);
        String details = (reason + " " + apiMessage).toLowerCase(Locale.US);

        // 1. Quota / rate limiting (the most common issue with class project keys).
        if (reason.contains("quotaexceeded")
                || reason.contains("dailylimitexceeded")
                || reason.contains("ratelimitexceeded")
                || reason.contains("userlimitexceeded")
                || httpCode == 429
                || details.contains("quota")) {
            return context.getString(R.string.error_quota_exceeded);
        }

        // 2. Missing, invalid, or restricted API key.
        if (reason.contains("keyinvalid")
                || reason.contains("apikey")
                || reason.contains("accessnotconfigured")
                || reason.contains("iprefererblocked")
                || details.contains("api key")
                || details.contains("api_key")
                || details.contains("not valid")
                || httpCode == 401) {
            return context.getString(R.string.error_invalid_api_key);
        }

        // 3. Other common HTTP status codes.
        if (httpCode == 400) {
            return context.getString(R.string.error_bad_request, httpCode);
        }
        if (httpCode == 403) {
            return context.getString(R.string.error_forbidden, httpCode);
        }
        if (httpCode == 404) {
            return context.getString(R.string.error_not_found, httpCode);
        }
        if (httpCode >= 500) {
            return context.getString(R.string.error_server_unavailable, httpCode);
        }

        return context.getString(R.string.error_api_generic, httpCode);
    }

    private static YouTubeErrorResponse parseErrorBody(ResponseBody errorBody) {
        if (errorBody == null) {
            return null;
        }
        try (ResponseBody body = errorBody) {
            return GSON.fromJson(body.string(), YouTubeErrorResponse.class);
        } catch (IOException | RuntimeException e) {
            // The error body may be empty or non-JSON; fall back to HTTP status handling.
            return null;
        }
    }

    private static String getFirstReason(YouTubeErrorResponse errorResponse) {
        if (errorResponse == null
                || errorResponse.getError() == null
                || errorResponse.getError().getErrors() == null
                || errorResponse.getError().getErrors().isEmpty()) {
            return "";
        }
        String reason = errorResponse.getError().getErrors().get(0).getReason();
        return reason == null ? "" : reason.toLowerCase(Locale.US);
    }

    private static String getApiMessage(YouTubeErrorResponse errorResponse) {
        if (errorResponse == null || errorResponse.getError() == null) {
            return "";
        }
        String message = errorResponse.getError().getMessage();
        return message == null ? "" : message;
    }
}
