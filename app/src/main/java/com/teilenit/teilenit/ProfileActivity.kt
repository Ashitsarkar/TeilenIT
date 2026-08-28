package com.teilenit.teilenit

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.view.MenuItem
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import java.text.SimpleDateFormat
import java.util.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var profileImageView: ImageView
    private lateinit var usernameTextView: TextView
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var dobEditText: EditText
    private lateinit var mobileEditText: EditText
    private lateinit var editButton: MaterialButton
    private lateinit var logout: MaterialButton
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private lateinit var websiteLink: TextView
    private lateinit var toolbar: Toolbar

    private var isEditMode = false
    private val calendar = Calendar.getInstance()
    private val dateFormatter = SimpleDateFormat("dd-MM-yyyy", Locale.US)

    // Firebase Authentication
    private lateinit var firebaseAuth: FirebaseAuth

    // Firebase Firestore
    private lateinit var firestore: FirebaseFirestore

    // Firebase Storage
    private lateinit var storageReference: StorageReference

    // Request code for image picker
    private val PICK_IMAGE_REQUEST = 1
    private val CAMERA_PERMISSION_REQUEST_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setTheme(R.style.AppTheme)

        // Set toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance()

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance()

        // Initialize Firebase Storage
        storageReference = FirebaseStorage.getInstance().reference

        // Initialize views
        profileImageView = findViewById(R.id.profileImageView)
        usernameTextView = findViewById(R.id.usernameTextView)
        nameEditText = findViewById(R.id.nameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        dobEditText = findViewById(R.id.dobEditText)
        mobileEditText = findViewById(R.id.mobileEditText)
        editButton = findViewById(R.id.editButton)
        logout = findViewById(R.id.logout)
        saveButton = findViewById(R.id.saveButton)
        cancelButton = findViewById(R.id.cancelButton)
        websiteLink = findViewById(R.id.websiteLink)

        // Check if the user is logged in or signed up
        if (isUserLoggedInOrSignedUp()) {
            // Load user data from Firestore and populate the fields
            loadUserDataFromFirestore()

            // Display user email and UID
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val userEmail = user.email
                // Open date picker dialog
                dobEditText.setOnClickListener { showDatePickerDialog() }

                // Set the email to the emailEditText field
                emailEditText.setText(userEmail)
            }
        } else {
            // Redirect to the login or signup page if the user is not logged in or signed up
            val intent = Intent(this, login::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Set initial values (if needed)
        usernameTextView.text = "Username"

        // Set initial visibility of editable fields and buttons
        setEditMode(false)

        // Add click listener to the Edit button
        editButton.setOnClickListener {
            // Toggle between view and edit mode
            isEditMode = !isEditMode
            setEditMode(isEditMode)
            // Enable or disable the click listener for the profileImageView based on the edit mode
            profileImageView.isClickable = isEditMode
        }

        // Add click listener to the Save button
        saveButton.setOnClickListener {
            // Check if the user is in edit mode before allowing the save operation
            if (isEditMode) {
                // Retrieve values from the nameEditText, emailEditText, dobEditText, and mobileEditText fields
                val name = nameEditText.text.toString().trim()
                val email = emailEditText.text.toString().trim()
                val dob = dobEditText.text.toString().trim()
                val mobile = mobileEditText.text.toString().trim()

                // Validate email and mobile number
                if (!isValidEmail(email)) {
                    emailEditText.error = "Invalid email address"
                    return@setOnClickListener
                }

                if (!isValidMobile(mobile)) {
                    mobileEditText.error = "Invalid mobile number"
                    return@setOnClickListener
                }

                // Save user data to Firestore and update the UI
                updateUserDataInFirestore(name, email, dob, mobile)

                // Display success message
                Toast.makeText(this@ProfileActivity, "Update successful!", Toast.LENGTH_SHORT).show()
                setEditMode(false) // Switch back to view mode
            }
        }

        logout.setOnClickListener {
            // Log out the user
            FirebaseAuth.getInstance().signOut()

            // Redirect to the login page
            val intent = Intent(this, login::class.java)
            startActivity(intent)
            finish()
        }


        // Add click listener to the Cancel button
        cancelButton.setOnClickListener {
            // Cancel any changes and switch back to view mode
            loadUserDataFromFirestore() // Reload user data to discard changes
            setEditMode(false)
        }

        // Add click listener to the DOB EditText to open date picker dialog
        dobEditText.setOnClickListener { showDatePickerDialog() }

        // Add click listener to the "Click here" link
        websiteLink.setOnClickListener { gotoUrl("http://teilenit.000.pe") }

        // Add click listener to the profileImageView for uploading photo (enabled only in edit mode)
        profileImageView.setOnClickListener {
            if (isEditMode) {
                openImagePicker()
            }
        }

        // Enable fullscreen for Android 10 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            }
        }
    }

    private fun loadUserDataFromFirestore() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            firestore.collection("users").document(userId).get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful && task.result != null) {
                        val document = task.result
                        if (document != null && document.exists()) {
                            // Retrieve user details from Firestore
                            val name = document.getString("fullName")
                            val userEmail = document.getString("email")
                            val dob = document.getString("dob")
                            val mobile = document.getString("mobile")
                            val username = document.getString("userName")

                            // Populate the fields with retrieved data
                            nameEditText.setText(name)
                            emailEditText.setText(userEmail)
                            dobEditText.setText(dob)
                            mobileEditText.setText(mobile)
                            usernameTextView.text = username

                            // Retrieve and display profile photo using Glide
                            val photoUrl = document.getString("photoUrl")

                            if (!photoUrl.isNullOrEmpty()) {
                                Glide.with(this)
                                    .load(photoUrl)
                                    .transform(CircleCrop())
                                    .into(profileImageView)
                            }
                        } else {
                            // Handle the case where the document does not exist
                            Toast.makeText(this@ProfileActivity, "User data not found", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        // Handle errors
                        Toast.makeText(this@ProfileActivity, "Failed to load user data", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    private fun updateUserDataInFirestore(name: String, email: String, dob: String, mobile: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            firestore.collection("users").document(userId)
                .update("fullName", name, "email", email, "dob", dob, "mobile", mobile)
                .addOnSuccessListener {
                    // DocumentSnapshot updated successfully
                    Toast.makeText(this@ProfileActivity, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    // Handle failure
                    Toast.makeText(this@ProfileActivity, "Failed to update user data", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun setEditMode(isEditMode: Boolean) {
        nameEditText.isEnabled = isEditMode
        emailEditText.isEnabled = isEditMode
        dobEditText.isEnabled = isEditMode
        mobileEditText.isEnabled = isEditMode
        saveButton.visibility = if (isEditMode) View.VISIBLE else View.GONE
        cancelButton.visibility = if (isEditMode) View.VISIBLE else View.GONE
        editButton.visibility = if (isEditMode) View.GONE else View.VISIBLE
        logout.visibility = if (isEditMode) View.GONE else View.VISIBLE
    }

    private fun showDatePickerDialog() {
        val maxCalendar = Calendar.getInstance()
        maxCalendar.timeInMillis = System.currentTimeMillis()

        val datePickerDialog = DatePickerDialog(
            this,
            { view, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                val formattedDate = dateFormatter.format(calendar.time)
                dobEditText.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.maxDate = maxCalendar.timeInMillis
        datePickerDialog.show()
    }

    private fun gotoUrl(url: String) {
        val uri = Uri.parse(url)
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun isValidEmail(email: String): Boolean {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidMobile(mobile: String): Boolean {
        val pattern = Regex("^\\+?[0-9]{10,}$")
        return pattern.matches(mobile)
    }

    private fun isUserLoggedInOrSignedUp(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser
        return user != null
    }

    private fun openImagePicker() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            imagePickerActivityResult.launch(intent)
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
        }
    }

    private val imagePickerActivityResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val uri: Uri? = data?.data
            uploadProfilePhoto(uri)
        }
    }

    private fun uploadProfilePhoto(uri: Uri?) {
        if (uri != null) {
            val imageName = UUID.randomUUID().toString()
            val imageRef = storageReference.child("profile_images/$imageName")

            imageRef.putFile(uri)
                .addOnSuccessListener { taskSnapshot: UploadTask.TaskSnapshot ->
                    imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        updateProfilePhotoUrlInFirestore(downloadUri.toString())
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this, "Failed to upload image", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateProfilePhotoUrlInFirestore(photoUrl: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            firestore.collection("users").document(userId)
                .update("photoUrl", photoUrl)
                .addOnSuccessListener {
                    Toast.makeText(this@ProfileActivity, "Profile photo updated successfully", Toast.LENGTH_SHORT).show()
                    Glide.with(this).load(photoUrl).into(profileImageView)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this@ProfileActivity, "Failed to update profile photo URL", Toast.LENGTH_SHORT).show()
                }
        }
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