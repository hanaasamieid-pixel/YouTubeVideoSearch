package com.example.youtubesearch;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private EditText searchInput;
    private Button searchButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private VideoAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput = findViewById(R.id.searchInput);
        searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        RecyclerView recyclerView = findViewById(R.id.resultsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VideoAdapter();
        recyclerView.setAdapter(adapter);

        searchButton.setOnClickListener(v -> searchVideos());
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchVideos();
                return true;
            }
            return false;
        });
    }

    private void searchVideos() {
        String query = searchInput.getText().toString().trim();
        if (query.isEmpty()) {
            searchInput.setError("Please enter a search term");
            return;
        }
        if (BuildConfig.YOUTUBE_API_KEY.equals("YOUR_YOUTUBE_API_KEY") ||
                BuildConfig.YOUTUBE_API_KEY.trim().isEmpty()) {
            statusText.setText("API key is missing. Add YOUTUBE_API_KEY to local.properties.");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Loading videos...");
        searchButton.setEnabled(false);

        executor.execute(() -> {
            try {
                String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
                String endpoint = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&q="
                        + encodedQuery + "&maxResults=10&key=" + BuildConfig.YOUTUBE_API_KEY;
                HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();
                InputStream stream = responseCode >= 200 && responseCode < 300
                        ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                }
                connection.disconnect();

                if (responseCode < 200 || responseCode >= 300) {
                    JSONObject errorRoot = new JSONObject(response.toString());
                    String message = errorRoot.optJSONObject("error") != null
                            ? errorRoot.getJSONObject("error").optString("message", "HTTP " + responseCode)
                            : "HTTP " + responseCode;
                    throw new Exception(message);
                }

                JSONObject root = new JSONObject(response.toString());
                JSONArray items = root.optJSONArray("items");
                List<Video> videos = new ArrayList<>();
                if (items != null) {
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);
                        JSONObject snippet = item.getJSONObject("snippet");
                        JSONObject thumbnails = snippet.optJSONObject("thumbnails");
                        JSONObject thumb = thumbnails != null ? thumbnails.optJSONObject("medium") : null;
                        if (thumb == null && thumbnails != null) thumb = thumbnails.optJSONObject("default");
                        String imageUrl = thumb != null ? thumb.optString("url", "") : "";
                        videos.add(new Video(
                                snippet.optString("title", "Untitled"),
                                snippet.optString("description", ""),
                                snippet.optString("publishedAt", ""),
                                snippet.optString("channelTitle", ""),
                                imageUrl
                        ));
                    }
                }

                runOnUiThread(() -> {
                    adapter.setVideos(videos);
                    statusText.setText(videos.isEmpty() ? "No videos found. Try another search." : videos.size() + " videos found.");
                    finishLoading();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    adapter.setVideos(new ArrayList<>());
                    statusText.setText("Search failed: " + e.getMessage());
                    finishLoading();
                    Toast.makeText(this, "Could not load videos. Check your internet/API key.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void finishLoading() {
        progressBar.setVisibility(View.GONE);
        searchButton.setEnabled(true);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
