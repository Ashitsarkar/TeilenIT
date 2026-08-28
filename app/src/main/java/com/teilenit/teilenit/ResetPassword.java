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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ResetPassword extends AppCompatActivity {

    EditText mnewpassword, mconfirmpassword;
    MaterialButton mconfirmbutton;

    // Firebase Authentication
    private FirebaseAuth firebaseAuth;

    // Firebase Firestore
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        // Set the theme to a light theme
        setTheme(R.style.AppTheme);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        mnewpassword = findViewById(R.id.newpassword);
        mconfirmpassword = findViewById(R.id.confirmpassword);
        mconfirmbutton = findViewById(R.id.confirmbutton);

        // Get the email from the intent
        String email = getIntent().getStringExtra("EMAIL_KEY");

        mconfirmbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String newpassword = mnewpassword.getText().toString().trim();
                String confirmpassword = mconfirmpassword.getText().toString().trim();

                if (TextUtils.isEmpty(newpassword)) {
                    mnewpassword.setError("Please Enter The Password");
                    return;
                }
                if (TextUtils.isEmpty(confirmpassword)) {
                    mconfirmpassword.setError("Please Enter The Password");
                    return;
                }

                if (newpassword.length() <= 8) {
                    mnewpassword.setError("Password must be at least 8 characters");
                    return;
                }
                if (confirmpassword.length() <= 8) {
                    mconfirmpassword.setError("Password must be at least 8 characters");
                    return;
                }

                if (newpassword.equals(confirmpassword)) {
                    // Call the resetPassword method for Firebase Authentication and Firestore update
                    resetPassword(email, newpassword);
                } else {
                    mconfirmpassword.setError("Passwords do not match");
                }
            }
        });
    }

    private void resetPassword(String email, String newPassword) {
        // Step 1: Update the password in Firebase Authentication
        firebaseAuth.getCurrentUser().updatePassword(newPassword)
                .addOnCompleteListener(updatePasswordTask -> {
                    if (updatePasswordTask.isSuccessful()) {
                        // Step 2: Retrieve the user's document from the "users" collection
                        firestore.collection("users").document(email).get()
                                .addOnCompleteListener(documentTask -> {
                                    if (documentTask.isSuccessful()) {
                                        // Step 3: Update the password field in the document
                                        DocumentSnapshot document = documentTask.getResult();
                                        if (document.exists()) {
                                            firestore.collection("users").document(email)
                                                    .update("password", newPassword)
                                                    .addOnCompleteListener(updateTask -> {
                                                        if (updateTask.isSuccessful()) {
                                                            // Password updated successfully
                                                            // Redirect to the login activity
                                                            Intent intent = new Intent(ResetPassword.this, login.class);
                                                            startActivity(intent);
                                                            finish();
                                                        } else {
                                                            // Update password field in the document failed, show an error message
                                                            Toast.makeText(ResetPassword.this, "Failed to update password in Firestore", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                        } else {
                                            // Document does not exist, show an error message
                                            Toast.makeText(ResetPassword.this, "User document does not exist in Firestore", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        // Retrieving user's document failed, show an error message
                                        Toast.makeText(ResetPassword.this, "Failed to retrieve user data from Firestore", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        // Password update in Firebase Authentication failed, show an error message
                        Toast.makeText(ResetPassword.this, "Failed to update password in Firebase Authentication", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}