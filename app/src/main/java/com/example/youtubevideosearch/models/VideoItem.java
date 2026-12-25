package com.example.youtubevideosearch.models;

import com.google.gson.annotations.SerializedName;

/**
 * Represents one video returned by the YouTube Data API v3 search.list endpoint.
 * The API returns nested JSON objects (id, snippet, thumbnails); the helper getters
 * below flatten those objects so the adapter can read the values easily.
 */
public class VideoItem {

    @SerializedName("kind")
    private String kind;

    @SerializedName("id")
    private VideoId id;

    @SerializedName("snippet")
    private Snippet snippet;

    public String getKind() {
        return kind;
    }

    public String getVideoId() {
        return id == null ? null : id.videoId;
    }

    public String getTitle() {
        return snippet == null ? null : snippet.title;
    }

    public String getDescription() {
        return snippet == null ? null : snippet.description;
    }

    public String getPublishTime() {
        return snippet == null ? null : snippet.publishTime;
    }

    public String getChannelTitle() {
        return snippet == null ? null : snippet.channelTitle;
    }

    /**
     * Returns the best available thumbnail URL (medium, then high, then default).
     * Medium (320x180) gives a good balance between quality and bandwidth.
     */
    public String getThumbnailUrl() {
        if (snippet == null || snippet.thumbnails == null) {
            return null;
        }
        ThumbnailImage image = snippet.thumbnails.medium;
        if (!hasUrl(image)) {
            image = snippet.thumbnails.high;
        }
        if (!hasUrl(image)) {
            image = snippet.thumbnails.defaultImage;
        }
        return hasUrl(image) ? image.url : null;
    }

    private boolean hasUrl(ThumbnailImage image) {
        return image != null && image.url != null && !image.url.trim().isEmpty();
    }

    /** The "id" object of a search result contains the video ID. */
    public static class VideoId {
        @SerializedName("kind")
        private String kind;

        @SerializedName("videoId")
        private String videoId;
    }

    /** The "snippet" object holds the human-readable video details. */
    public static class Snippet {
        @SerializedName("title")
        private String title;

        @SerializedName("description")
        private String description;

        @SerializedName("publishTime")
        private String publishTime;

        @SerializedName("channelTitle")
        private String channelTitle;

        @SerializedName("thumbnails")
        private ThumbnailMap thumbnails;
    }

    /** Thumbnail sizes provided by the API; "default" is a Java keyword so it is renamed. */
    public static class ThumbnailMap {
        @SerializedName("default")
        private ThumbnailImage defaultImage;

        @SerializedName("medium")
        private ThumbnailImage medium;

        @SerializedName("high")
        private ThumbnailImage high;
    }

    public static class ThumbnailImage {
        @SerializedName("url")
        private String url;

        @SerializedName("width")
        private int width;

        @SerializedName("height")
        private int height;
    }
}
