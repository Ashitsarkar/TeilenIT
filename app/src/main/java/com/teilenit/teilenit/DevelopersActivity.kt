package com.teilenit.teilenit

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.snackbar.Snackbar

class DevelopersActivity : AppCompatActivity() {

    // XML ids for Views
    private lateinit var toolbar: Toolbar
    private val exploreProjectsButton: Button by lazy { findViewById(R.id.exploreProjectsButton) }
    private val clickableTextView: TextView by lazy { findViewById(R.id.myButton) }
    private val imageView: ImageView by lazy { findViewById(R.id.myImageView) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the content view to the XML layout file
        setContentView(R.layout.activity_developers)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        // Set the theme to a light theme
        setTheme(R.style.AppTheme)

        // Initialize the UI components
        initUI()

        // Set toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Enable fullscreen for Android 10 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            }
        }
    }

    private fun initUI() {
        // Set a click listener for the "Explore Projects" Button
        exploreProjectsButton.setOnClickListener {
            onExploreClick()
        }

        // Set a click listener for the clickable TextView
        clickableTextView.setOnClickListener {
            onTextClick()
        }

        // Set a click listener for the ImageView
        imageView.setOnClickListener {
            onImageClick()
        }
    }

    private fun onExploreClick() {
        // Logic to handle the click event of "Explore Projects" Button
        // Let's simulate launching a new activity to display a list of projects
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)

        // You might also want to log the click event for analytics purposes
        logAnalyticsEvent("ExploreProjectsButtonClick")

        // Or, you can show a toast message:
        // Toast.makeText(this, "Explore Projects Button Clicked", Toast.LENGTH_SHORT).show()
    }

    private fun onTextClick() {
        // Logic to handle the click event of clickable TextView
        // Let's change the text when the TextView is clicked
        clickableTextView.text = "Text Clicked!"
        // You might also want to show a Snackbar to provide feedback
        Snackbar.make(clickableTextView, "Text Clicked!", Snackbar.LENGTH_SHORT).show()
        // Additionally, log the click event for analytics purposes
        logAnalyticsEvent("TextClick")
        // Customize the logic based on what you want to happen when the TextView is clicked.
    }

    private fun logAnalyticsEvent(eventName: String) {
        // Simulate logging an analytics event
        // In a real application, you would integrate with your analytics platform
        // For example, Firebase Analytics, Google Analytics, etc.
        Log.d("Analytics", "Event: $eventName logged.")
    }

    private fun onImageClick() {
        // For example, let's change the image when the ImageView is clicked
        imageView.setImageResource(R.drawable.message)
        // You might also want to show a Toast message for feedback
        Toast.makeText(this, "Image Clicked!", Toast.LENGTH_SHORT).show()
        // Additionally, log the click event for analytics purposes
        logAnalyticsEvent("ImageClick")
        // Customize the logic based on what you want to happen when the ImageView is clicked.
    }

    // Handle back press via toolbar navigation
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}