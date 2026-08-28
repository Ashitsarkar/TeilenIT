package com.teilenit.teilenit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ForgotPassword extends AppCompatActivity {

    EditText memail;
    MaterialButton msendbutton;

    // Firebase Authentication
    private FirebaseAuth firebaseAuth;

    // Firebase Firestore
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        // Set the theme to a light theme
        setTheme(R.style.AppTheme);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        memail = findViewById(R.id.email);
        msendbutton = findViewById(R.id.sendbutton);

        msendbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the entered email
                String enteredEmail = memail.getText().toString().trim();

                // Check if the entered email is not empty
                if (TextUtils.isEmpty(enteredEmail)) {
                    memail.setError("Please enter your email");
                    return;
                }

                // Check if the entered email exists in Firebase Authentication
                checkEmailExists(enteredEmail);
            }
        });
    }

    private void checkEmailExists(String email) {
        firestore.collection("users").whereEqualTo("email", email.toLowerCase()).get()

                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult() != null && !task.getResult().isEmpty()) {
                            // User with the entered email exists in the "users" collection
                            // Start the ResetPassword activity or perform other actions
                            Intent intent = new Intent(ForgotPassword.this, ResetPassword.class);
                            intent.putExtra("EMAIL_KEY", email);
                            startActivity(intent);
                            finish();
                        } else {
                            // User with the entered email doesn't exist in the "users" collection
                            Toast.makeText(ForgotPassword.this, "Email is not registered", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Error occurred, show an error message
                        String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(ForgotPassword.this, "Error checking email: " + errorMessage, Toast.LENGTH_SHORT).show();

                        // Log the detailed error message for debugging
                        Log.d("ForgotPassword", "Checking email: " + email);
                    }
                });
    }
}