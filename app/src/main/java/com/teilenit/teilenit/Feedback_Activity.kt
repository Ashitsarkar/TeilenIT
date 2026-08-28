package com.teilenit.teilenit

import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton
import java.io.DataOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class FeedbackActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var overallExperienceRatingBar: RatingBar
    private lateinit var qualityRatingBar: RatingBar
    private lateinit var relevanceRatingBar: RatingBar
    private lateinit var additionalFeedbackEditText: EditText
    private lateinit var featureRequestCheckBox: CheckBox
    private lateinit var improvementSuggestionsEditText: EditText
    private lateinit var difficultyOptionsRadioGroup: RadioGroup
    private lateinit var detailedExplanationEditText: EditText
    private lateinit var submitButton: MaterialButton
    private lateinit var toolbar: Toolbar

    private val FEEDBACK_URL = "https://formspree.io/f/xknalyjg" // Replace with your actual feedback submission URL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        // Set the theme to a light theme
        setTheme(R.style.AppTheme)

        // Initialize UI elements
        initializeUIElements()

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

        // Set a click listener for the submit button
        submitButton.setOnClickListener {
            // Check for input validation
            if (isValidInput()) {
                // Handle feedback submission
                submitFeedback()
            } else {
                showToast("Please fill in all required fields.")
            }

        }

        // Set a listener to uncheck other radio buttons when a new one is selected
        difficultyOptionsRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            // Uncheck other radio buttons
            for (i in 0 until difficultyOptionsRadioGroup.childCount) {
                val view: View = difficultyOptionsRadioGroup.getChildAt(i)
                if (view is RadioButton) {
                    val radioButton: RadioButton = view
                    if (radioButton.id != checkedId) {
                        radioButton.isChecked = false
                    }
                }
            }
        }
    }

    // Initialize UI elements
    private fun initializeUIElements() {
        toolbar = findViewById(R.id.toolbar)
        nameEditText = findViewById(R.id.nameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        overallExperienceRatingBar = findViewById(R.id.overallExperienceRatingBar)
        qualityRatingBar = findViewById(R.id.qualityRatingBar)
        relevanceRatingBar = findViewById(R.id.relevanceRatingBar)
        additionalFeedbackEditText = findViewById(R.id.additionalFeedbackEditText)
        featureRequestCheckBox = findViewById(R.id.featureRequestCheckBox)
        improvementSuggestionsEditText = findViewById(R.id.improvementSuggestionsEditText)
        difficultyOptionsRadioGroup = findViewById(R.id.difficultyOptionsRadioGroup)
        detailedExplanationEditText = findViewById(R.id.detailedExplanationEditText)
        submitButton = findViewById(R.id.submitButton)
    }

    // Check if name and email are valid (not empty)
    private fun isValidInput(): Boolean {
        return !nameEditText.text.toString().trim { it <= ' ' }.isEmpty() &&
                !emailEditText.text.toString().trim { it <= ' ' }.isEmpty()
    }

    // Handle feedback submission
    private fun submitFeedback() {
        Thread {
            try {
                val url = URL(FEEDBACK_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                // Prepare the data to be sent
                val postData: MutableMap<String, String> = HashMap()
                postData["name"] = nameEditText.text.toString()
                postData["email"] = emailEditText.text.toString()
                postData["overall_experience"] = overallExperienceRatingBar.rating.toString()
                postData["quality"] = qualityRatingBar.rating.toString()
                postData["relevance"] = relevanceRatingBar.rating.toString()
                postData["additional_feedback"] = additionalFeedbackEditText.text.toString()
                postData["feature_request"] = featureRequestCheckBox.isChecked.toString()
                postData["improvement_suggestions"] = improvementSuggestionsEditText.text.toString()
                postData["difficulty_option"] = getSelectedDifficultyOption()
                postData["detailed_explanation"] = detailedExplanationEditText.text.toString()

                // Build the POST data string
                val postDataString = StringBuilder()
                for ((key, value) in postData) {
                    if (postDataString.isNotEmpty()) {
                        postDataString.append('&')
                    }
                    postDataString.append(key).append('=').append(value)
                }

                // Write the POST data to the connection
                DataOutputStream(conn.outputStream).use { wr -> wr.write(postDataString.toString().toByteArray()) }

                // Check the response code
                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    showToast("Feedback submitted successfully!")
                } else {
                    showToast("Failed to submit feedback. Please try again later")
                }
            } catch (e: IOException) {
                e.printStackTrace()
                showToast("Failed to submit feedback. Please try again later")
            }
        }.start()
    }

    // Get the selected difficulty option
    private fun getSelectedDifficultyOption(): String {
        val selectedRadioButtonId = difficultyOptionsRadioGroup.checkedRadioButtonId
        if (selectedRadioButtonId != -1) {
            val selectedRadioButton = findViewById<RadioButton>(selectedRadioButtonId)
            return selectedRadioButton.text.toString()
        }
        return ""
    }

    // Show a toast message
    private fun showToast(message: String) {
        runOnUiThread { Toast.makeText(this@FeedbackActivity, message, Toast.LENGTH_SHORT).show() }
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

