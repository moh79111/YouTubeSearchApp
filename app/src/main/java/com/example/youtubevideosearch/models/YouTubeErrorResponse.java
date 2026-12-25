package com.example.youtubevideosearch.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Model for the JSON error body returned by the YouTube Data API. */
public class YouTubeErrorResponse {

    @SerializedName("error")
    private ErrorDetails error;

    public ErrorDetails getError() {
        return error;
    }

    public static class ErrorDetails {
        @SerializedName("code")
        private int code;

        @SerializedName("message")
        private String message;

        @SerializedName("errors")
        private List<ErrorItem> errors;

        public int getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public List<ErrorItem> getErrors() {
            return errors;
        }
    }

    public static class ErrorItem {
        @SerializedName("domain")
        private String domain;

        @SerializedName("reason")
        private String reason;

        @SerializedName("message")
        private String message;

        public String getDomain() {
            return domain;
        }

        public String getReason() {
            return reason;
        }

        public String getMessage() {
            return message;
        }
    }
}
