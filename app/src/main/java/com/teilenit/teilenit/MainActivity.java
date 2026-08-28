package com.teilenit.teilenit;

import android.Manifest;
import android.app.DownloadManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.common.reflect.TypeToken;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;
import java.io.File;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;


@SuppressWarnings("ALL")
public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE = 123;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private FirebaseMessaging firebaseMessaging;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Your default logic goes here
        checkForNewFiles();
        requestVibrationPermission();


        // Set the theme to a light theme
        setTheme(R.style.AppTheme);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        bottomNavigationView = findViewById(R.id.bottom_nav);
        bottomNavigationView.setOnNavigationItemSelectedListener(navigationItemSelectedListener);
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            // If not signed in, navigate to the login screen or perform other authentication-related actions.
            startActivity(new Intent(MainActivity.this, login.class));
            finish(); // Optional: Close the MainActivity if the user is not signed in
        }
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            item.setChecked(true);
            Fragment selectedFragment = null;
            if (item.getItemId() == R.id.home) {
                selectedFragment = new HomeFragment();
            } else if (item.getItemId() == R.id.upload) {
                selectedFragment = new UploadFragment();
            } else if (item.getItemId() == R.id.help) {
                selectedFragment = new HelpFragment();
            } else if (item.getItemId() == R.id.content) {
                selectedFragment = new ContentFragment();
            } else if (item.getItemId() == R.id.settings) {
                selectedFragment = new SettingsFragment();
            }
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selectedFragment, null).addToBackStack(null).commit();
            return true;
        }
    };
    private void checkForNewFiles() {
        // This show a notification when the app starts
  /*  String welcomeNotificationContent = "Welcome! Check out our new features.";
    showNotification("App Started", welcomeNotificationContent);*/

        // Check the number of files currently downloading
        int downloadingFilesCount = MainActivity.getDownloadingFilesCount(this);

        // Log or display the count (for testing purposes)
        Log.d("DownloadActivity", "Downloading Files Count: " + downloadingFilesCount);
        if (downloadingFilesCount > 0) {
            String downloadingNotificationContent = "Files are currently downloading. Count: " + downloadingFilesCount;
            showNotification("Downloading Files", downloadingNotificationContent);
        }

        // Add logic to check if files have been successfully downloaded
        List<String> processedFiles = getProcessedFilesList();
        int newFilesDownloadedCount = getNewFilesDownloadedCount();

        if (newFilesDownloadedCount > 0) {
            List<String> newFiles = getNewlyDownloadedFiles(processedFiles);

            if (!newFiles.isEmpty()) {
                // Update the list of processed files
                updateProcessedFilesList(newFiles);

                String downloadedNotificationContent = "You have downloaded " + newFiles.size() + " new file(s).";
                showNotification("New Files Downloaded", downloadedNotificationContent);
            }
        }
    }


    private List<String> getProcessedFilesList() {
        // Retrieve the list of processed files from your storage (e.g., SharedPreferences)
        // If the list does not exist or is empty, initialize an empty list
        SharedPreferences sharedPreferences = getSharedPreferences("processed_files", Context.MODE_PRIVATE);
        String filesJson = sharedPreferences.getString("files", "");

        Type listType = new TypeToken<List<String>>() {}.getType();

        // If filesJson is empty or null, return an empty list
        return new Gson().fromJson(filesJson, listType) != null
                ? new Gson().fromJson(filesJson, listType)
                : new ArrayList<>();
    }

    private void updateProcessedFilesList(List<String> newFiles) {
        // Update the list of processed files and save it to your storage
        // Example using SharedPreferences:
        SharedPreferences sharedPreferences = getSharedPreferences("processed_files", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        List<String> processedFiles = getProcessedFilesList();
        processedFiles.addAll(newFiles);

        String filesJson = new Gson().toJson(processedFiles);
        editor.putString("files", filesJson);
        editor.apply();
    }


    private List<String> getNewlyDownloadedFiles(List<String> processedFiles) {
        // Implement logic to filter out already processed files
        List<String> newFiles = new ArrayList<>();

        // Assume files are downloaded in the "Downloads" directory
        File internalFilesDir = getExternalFilesDir(null);
        if (internalFilesDir != null && internalFilesDir.exists()) {
            File downloadDirectory = new File(internalFilesDir, "Downloads/com.example.teilenit/");
            if (downloadDirectory.exists() && downloadDirectory.isDirectory()) {
                File[] files = downloadDirectory.listFiles();
                if (files != null) {
                    for (File file : files) {
                        // Check if the file has not been processed before
                        if (!processedFiles.contains(file.getName())) {
                            newFiles.add(file.getName());
                        }
                    }
                }
            }
        }
        return newFiles;
    }

    public static int getDownloadingFilesCount(Context context) {
        // Initialize count
        int count = 0;

        // Set up the DownloadManager
        DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);

        if (downloadManager != null) {
            // Create a query to filter downloads in progress
            DownloadManager.Query query = new DownloadManager.Query();
            query.setFilterByStatus(DownloadManager.STATUS_RUNNING);

            // Perform the query
            Cursor cursor = downloadManager.query(query);

            // Count the number of ongoing downloads
            if (cursor != null) {
                count = cursor.getCount();
                cursor.close();
            }
        }
        return count;
    }

    private int getNewFilesDownloadedCount() {
        // Implement logic to count the number of new files downloaded
        int count = 0;

        // Assume files are downloaded in the "Downloads" directory
        File internalFilesDir = getExternalFilesDir(null);
        if (internalFilesDir != null && internalFilesDir.exists()) {
            File downloadDirectory = new File(internalFilesDir, "Downloads/com.example.teilenit/");
            if (downloadDirectory.exists() && downloadDirectory.isDirectory()) {
                File[] files = downloadDirectory.listFiles();
                if (files != null) {
                    count = files.length;
                }
            }
        }
        return count;
    }

    private void requestVibrationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.VIBRATE) != PackageManager.PERMISSION_GRANTED) {
            // Request the permission if it is not granted
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.VIBRATE}, REQUEST_CODE);
        }
    }

    private void showNotification(String title, String content) {
        // Your notification logic here
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        // Check if the Android version is Oreo or higher, as Notification Channels are required for Oreo and above
        createNotificationChannel(notificationManager);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "default_channel_id")
                .setContentTitle(title)
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_notification) // Replace with your own notification icon
                .setAutoCancel(true);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED) {
            // If permission is granted, show the notification with vibration
            long[] customVibrationPattern = new long[]{100, 200, 300, 400, 500, 60, 700, 800, 900};
            builder.setVibrate(customVibrationPattern);
        }

        // Show the notification
        notificationManager.notify(getUniqueNotificationId(), builder.build());
    }

    // Create Notification Channel if the Android version is Oreo or higher
    private void createNotificationChannel(NotificationManagerCompat notificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "default_channel_id",
                    "Default Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Default Channel Description");
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }
    }

    // Generate a unique notification ID to avoid conflicts
    private int getUniqueNotificationId() {
        return (int) System.currentTimeMillis();
    }
    }