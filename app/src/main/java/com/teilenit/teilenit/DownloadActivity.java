package com.teilenit.teilenit;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.GridView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class DownloadActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private GridView gridView;
    private DownloadAdapter downloadAdapter;
    private List<File> filesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_download);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Set up the toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Objects.requireNonNull(getSupportActionBar()).setTitle("Downloads"); // Set heading here
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Display back button
        gridView = findViewById(R.id.gridView);
        filesList = new ArrayList<>();

        // Populate filesList with downloaded files from storage
        loadFiles();

        downloadAdapter = new DownloadAdapter(this, filesList);
        gridView.setAdapter(downloadAdapter);
    }

    private void loadFiles() {
        // Add code to load files from storage directory
        // Get files from the directory where you saved the downloads
        File downloadDirectory = new File(getExternalFilesDir(null), "Downloads/com.example.teilenit/");
        if (downloadDirectory.exists() && downloadDirectory.isDirectory()) {
            File[] files = downloadDirectory.listFiles();
            if (files != null) {
                // Group files by date
                Map<String, List<File>> filesByDate = new HashMap<>();
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                for (File file : files) {
                    long lastModified = file.lastModified();
                    Date date = new Date(lastModified);
                    String formattedDate = dateFormat.format(date);
                    List<File> fileList = filesByDate.get(formattedDate);
                    if (fileList == null) {
                        fileList = new ArrayList<>();
                        filesByDate.put(formattedDate, fileList);
                    }
                    fileList.add(file);
                }

                // Add files grouped by date with separator to fileList
                for (Map.Entry<String, List<File>> entry : filesByDate.entrySet()) {
                    String date = entry.getKey();
                    List<File> fileList = entry.getValue();
                    // Add date as a separator to the fileList
                    filesList.add(new File(date));
                    // Add files for the date to the fileList
                    filesList.addAll(fileList);
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_download, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Filter filesList based on newText
                downloadAdapter.getFilter().filter(newText);
                return true;
            }
        });

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Handle the home button press
            finish(); // You can also use finish() if you want to close this activity
            return true;
        }

        // Handle other menu items if any
        return super.onOptionsItemSelected(item);
    }
}
