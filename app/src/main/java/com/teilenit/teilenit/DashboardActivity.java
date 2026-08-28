package com.teilenit.teilenit;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import java.util.Objects;

public class DashboardActivity extends AppCompatActivity {

    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Set up the toolbar with heading
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Dashboard"); // Set heading here
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Display back button

        // Initialize views and handle functionality here
        TextView tvAchievements = findViewById(R.id.tvAchievements);
        TextView tvTutorials = findViewById(R.id.tvTutorials);
        TextView tvQuizzes = findViewById(R.id.tvQuizzes);
        TextView tvRewards = findViewById(R.id.tvRewards);
        TextView tvLeaderboards = findViewById(R.id.tvLeaderboards);
        TextView tvRecommendations = findViewById(R.id.tvRecommendations);
        TextView tvProgress = findViewById(R.id.tvProgress);
        TextView tvEmoticons = findViewById(R.id.tvEmoticons);
        TextView tvDailyChallenges = findViewById(R.id.tvDailyChallenges);

        tvAchievements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle click event for Achievements
            }
        });

        // Add onClickListeners for other TextViews as needed
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}