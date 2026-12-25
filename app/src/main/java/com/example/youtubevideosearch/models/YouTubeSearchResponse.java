package com.example.youtubevideosearch.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Root model for a successful YouTube Data API v3 search.list response. */
public class YouTubeSearchResponse {

    @SerializedName("kind")
    private String kind;

    @SerializedName("nextPageToken")
    private String nextPageToken;

    @SerializedName("pageInfo")
    private PageInfo pageInfo;

    @SerializedName("items")
    private List<VideoItem> items;

    public String getKind() {
        return kind;
    }

    public String getNextPageToken() {
        return nextPageToken;
    }

    public PageInfo getPageInfo() {
        return pageInfo;
    }

    public List<VideoItem> getItems() {
        return items;
    }

    public static class PageInfo {
        @SerializedName("totalResults")
        private int totalResults;

        @SerializedName("resultsPerPage")
        private int resultsPerPage;

        public int getTotalResults() {
            return totalResults;
        }

        public int getResultsPerPage() {
            return resultsPerPage;
        }
    }
}
