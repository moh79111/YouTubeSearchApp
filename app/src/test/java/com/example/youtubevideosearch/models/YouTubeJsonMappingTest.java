package com.example.youtubevideosearch.models;

import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/** Verifies that Gson maps the YouTube Data API v3 JSON into our model classes. */
public class YouTubeJsonMappingTest {

    private static final String SEARCH_JSON = "{"
            + "\"kind\":\"youtube#searchListResponse\","
            + "\"nextPageToken\":\"CAoQAA\","
            + "\"pageInfo\":{\"totalResults\":100,\"resultsPerPage\":25},"
            + "\"items\":[{"
            + "  \"kind\":\"youtube#searchResult\","
            + "  \"id\":{\"kind\":\"youtube#video\",\"videoId\":\"dQw4w9WgXcQ\"},"
            + "  \"snippet\":{"
            + "    \"title\":\"Android &amp; Java Tutorial\","
            + "    \"description\":\"Learn Android development.\","
            + "    \"publishTime\":\"2024-05-10T12:34:56Z\","
            + "    \"channelTitle\":\"Example Channel\","
            + "    \"thumbnails\":{"
            + "      \"default\":{\"url\":\"https://i.ytimg.com/vi/dQw4w9WgXcQ/default.jpg\"},"
            + "      \"medium\":{\"url\":\"https://i.ytimg.com/vi/dQw4w9WgXcQ/mqdefault.jpg\"},"
            + "      \"high\":{\"url\":\"https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg\"}"
            + "    }"
            + "  }"
            + "}]}";

    private static final String ERROR_JSON = "{"
            + "\"error\":{"
            + "  \"code\":403,"
            + "  \"message\":\"The request cannot be completed because you have exceeded your quota.\","
            + "  \"errors\":[{\"domain\":\"usageLimits\",\"reason\":\"quotaExceeded\",\"message\":\"Quota exceeded\"}]"
            + "}}";

    @Test
    public void mapsSuccessfulSearchResponse() {
        YouTubeSearchResponse response = new Gson().fromJson(SEARCH_JSON, YouTubeSearchResponse.class);
        assertNotNull(response);
        assertEquals("CAoQAA", response.getNextPageToken());
        assertEquals(25, response.getPageInfo().getResultsPerPage());
        assertEquals(1, response.getItems().size());

        VideoItem video = response.getItems().get(0);
        assertEquals("dQw4w9WgXcQ", video.getVideoId());
        assertEquals("Android &amp; Java Tutorial", video.getTitle());
        assertEquals("Learn Android development.", video.getDescription());
        assertEquals("2024-05-10T12:34:56Z", video.getPublishTime());
        assertEquals("Example Channel", video.getChannelTitle());
        assertEquals("https://i.ytimg.com/vi/dQw4w9WgXcQ/mqdefault.jpg", video.getThumbnailUrl());
    }

    @Test
    public void mapsQuotaErrorResponse() {
        YouTubeErrorResponse response = new Gson().fromJson(ERROR_JSON, YouTubeErrorResponse.class);
        assertNotNull(response);
        assertNotNull(response.getError());
        assertEquals(403, response.getError().getCode());
        assertEquals("quotaExceeded", response.getError().getErrors().get(0).getReason());
    }

    @Test
    public void handlesMissingThumbnail() {
        String json = "{\"id\":{\"videoId\":\"abc\"},\"snippet\":{\"title\":\"No thumbnails\"}}";
        VideoItem video = new Gson().fromJson(json, VideoItem.class);
        assertNull(video.getThumbnailUrl());
        assertNull(video.getDescription());
    }
}
