package com.example.youtubevideosearch.activities;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.youtubevideosearch.BuildConfig;
import com.example.youtubevideosearch.R;
import com.example.youtubevideosearch.adapters.VideoAdapter;
import com.example.youtubevideosearch.models.VideoItem;
import com.example.youtubevideosearch.models.YouTubeSearchResponse;
import com.example.youtubevideosearch.network.RetrofitClient;
import com.example.youtubevideosearch.network.YouTubeApiService;
import com.example.youtubevideosearch.utils.ApiErrorUtils;
import com.example.youtubevideosearch.utils.NetworkUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Main screen of the YouTube Video Search app.
 * Handles user input, sorting/filtering options, asynchronous Retrofit requests,
 * loading feedback, and all error / empty states.
 */
public class MainActivity extends AppCompatActivity {

    private static final int MAX_RESULTS = 25;
    private static final String PLACEHOLDER_KEY_MARKER = "PUT_YOUR";

    private EditText searchEditText;
    private Button searchButton;
    private Spinner sortSpinner;
    private Spinner durationSpinner;
    private ProgressBar progressBar;
    private TextView statusTextView;
    private RecyclerView videosRecyclerView;

    private VideoAdapter videoAdapter;
    private Call<YouTubeSearchResponse> activeCall;
    private boolean isLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchEditText = findViewById(R.id.editSearchQuery);
        searchButton = findViewById(R.id.buttonSearch);
        sortSpinner = findViewById(R.id.spinnerSort);
        durationSpinner = findViewById(R.id.spinnerDuration);
        progressBar = findViewById(R.id.progressBar);
        statusTextView = findViewById(R.id.textStatus);
        videosRecyclerView = findViewById(R.id.recyclerViewVideos);

        setupRecyclerView();
        setupSpinners();
        setupSearchListeners();

        // Show a friendly starting state before the first search.
        showWelcomeState();
    }

    private void setupRecyclerView() {
        videoAdapter = new VideoAdapter(new VideoAdapter.OnVideoClickListener() {
            @Override
            public void onVideoClick(VideoItem video) {
                openVideoInBrowser(video);
            }
        });

        videosRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        videosRecyclerView.setAdapter(videoAdapter);
        // Fixed size improves scrolling performance (item heights do not change).
        videosRecyclerView.setHasFixedSize(true);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> durationAdapter = ArrayAdapter.createFromResource(
                this, R.array.duration_options, android.R.layout.simple_spinner_item);
        durationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        durationSpinner.setAdapter(durationAdapter);

        // Changing an option automatically refreshes results if a query is already present.
        AdapterView.OnItemSelectedListener optionListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view,
                                               int position, long id) {
                        if (!isLoading && hasQuery()) {
                            performSearch();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        // Nothing to do.
                    }
                };
        sortSpinner.setOnItemSelectedListener(optionListener);
        durationSpinner.setOnItemSelectedListener(optionListener);
    }

    private void setupSearchListeners() {
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch();
            }
        });

        // Allow searching with the keyboard's Search / Enter action.
        searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null
                        && event.getAction() == KeyEvent.ACTION_DOWN
                        && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
                if (isSearchAction) {
                    performSearch();
                    return true;
                }
                return false;
            }
        });
    }

    /** Validates input and starts an asynchronous search request. */
    private void performSearch() {
        // Ignore duplicate taps while a request is already running.
        if (isLoading) {
            return;
        }

        String query = searchEditText.getText().toString().trim();
        if (query.isEmpty()) {
            showStatus(getString(R.string.error_empty_query), true);
            return;
        }

        if (!isApiKeyConfigured()) {
            showStatus(getString(R.string.error_missing_api_key), true);
            return;
        }

        if (!NetworkUtils.isNetworkAvailable(this)) {
            showStatus(getString(R.string.error_no_internet), true);
            return;
        }

        hideKeyboard();
        cancelActiveCall();
        videoAdapter.clearVideos();
        setLoading(true);

        YouTubeApiService apiService = RetrofitClient.getApiService();
        activeCall = apiService.searchVideos(
                "snippet",
                "video",
                query,
                MAX_RESULTS,
                getSelectedOrder(),
                getSelectedDuration(),
                BuildConfig.YOUTUBE_API_KEY.trim()
        );

        // Retrofit enqueue() runs the HTTP request on a background thread.
        activeCall.enqueue(new Callback<YouTubeSearchResponse>() {
            @Override
            public void onResponse(@NonNull Call<YouTubeSearchResponse> call,
                                   @NonNull Response<YouTubeSearchResponse> response) {
                setLoading(false);

                if (!response.isSuccessful()) {
                    showStatus(ApiErrorUtils.getUserFriendlyMessage(
                            MainActivity.this, response.code(), response.errorBody()), true);
                    return;
                }

                YouTubeSearchResponse body = response.body();
                if (body == null || body.getItems() == null) {
                    showStatus(getString(R.string.error_unexpected_response), true);
                    return;
                }

                // Skip any malformed result that does not contain a video ID or title.
                List<VideoItem> validVideos = new ArrayList<>();
                for (VideoItem item : body.getItems()) {
                    if (item != null && item.getVideoId() != null && item.getTitle() != null) {
                        validVideos.add(item);
                    }
                }

                if (validVideos.isEmpty()) {
                    showStatus(getString(R.string.state_no_results, query), false);
                    return;
                }

                statusTextView.setVisibility(View.GONE);
                videosRecyclerView.setVisibility(View.VISIBLE);
                videoAdapter.setVideos(validVideos);
                videosRecyclerView.scrollToPosition(0);
            }

            @Override
            public void onFailure(@NonNull Call<YouTubeSearchResponse> call,
                                  @NonNull Throwable t) {
                // A cancelled request is replaced by a newer one, so ignore it.
                if (call.isCanceled()) {
                    return;
                }
                setLoading(false);

                if (t instanceof IOException && !NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    showStatus(getString(R.string.error_no_internet), true);
                } else {
                    showStatus(getString(R.string.error_network_failure), true);
                }
            }
        });
    }

    /** Maps the sort Spinner selection to the YouTube API "order" parameter. */
    private String getSelectedOrder() {
        switch (sortSpinner.getSelectedItemPosition()) {
            case 1:
                return "viewCount";
            case 2:
                return "rating";
            case 3:
                return "date";
            case 0:
            default:
                return "relevance";
        }
    }

    /** Maps the duration Spinner selection to the "videoDuration" parameter. */
    private String getSelectedDuration() {
        switch (durationSpinner.getSelectedItemPosition()) {
            case 1:
                return "short";   // less than 4 minutes
            case 2:
                return "medium";  // 4 to 20 minutes
            case 3:
                return "long";    // more than 20 minutes
            case 0:
            default:
                // Null makes Retrofit omit the parameter completely ("any duration").
                return null;
        }
    }

    private boolean hasQuery() {
        return !searchEditText.getText().toString().trim().isEmpty();
    }

    private boolean isApiKeyConfigured() {
        String key = BuildConfig.YOUTUBE_API_KEY.trim();
        return !key.isEmpty() && !key.contains(PLACEHOLDER_KEY_MARKER) && key.length() >= 20;
    }

    private void setLoading(boolean loading) {
        isLoading = loading;
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        if (loading) {
            statusTextView.setVisibility(View.GONE);
            videosRecyclerView.setVisibility(View.GONE);
        }
    }

    private void showWelcomeState() {
        showStatus(getString(R.string.state_welcome), false);
    }

    /** Displays an empty-state or error message and hides the results list. */
    private void showStatus(String message, boolean isError) {
        progressBar.setVisibility(View.GONE);
        videosRecyclerView.setVisibility(View.GONE);
        statusTextView.setText(message);
        statusTextView.setCompoundDrawablesWithIntrinsicBounds(
                0,
                isError ? R.drawable.ic_status_error : R.drawable.ic_status_search,
                0,
                0
        );
        statusTextView.setTextColor(ContextCompat.getColor(
                this, isError ? R.color.status_error : R.color.text_secondary));
        statusTextView.setVisibility(View.VISIBLE);
    }

    private void hideKeyboard() {
        InputMethodManager inputManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputManager != null && getCurrentFocus() != null) {
            inputManager.hideSoftInputFromWindow(
                    getCurrentFocus().getWindowToken(), 0);
        }
    }

    private void cancelActiveCall() {
        if (activeCall != null && !activeCall.isCanceled()) {
            activeCall.cancel();
        }
        activeCall = null;
    }

    /** Optional convenience: tapping a card opens the video on YouTube or in a browser. */
    private void openVideoInBrowser(VideoItem video) {
        String videoId = video.getVideoId();
        if (videoId == null || videoId.trim().isEmpty()) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/watch?v=" + videoId));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel any in-flight request so callbacks never leak the destroyed Activity.
        cancelActiveCall();
    }
}
