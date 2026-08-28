package com.teilenit.teilenit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignUp extends AppCompatActivity {

    EditText mfullname, musername, memail, mpassword, mRepassword;
    TextView msignin;
    MaterialButton msignupbutton;

    // Firebase Authentication
    private FirebaseAuth firebaseAuth;

    // Firebase Firestore
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // Set the theme to a light theme
        setTheme(R.style.AppTheme);

        mfullname = findViewById(R.id.fullname);
        musername = findViewById(R.id.username);
        memail = findViewById(R.id.email);
        mpassword = findViewById(R.id.password);
        mRepassword = findViewById(R.id.Repassword);
        msignupbutton = findViewById(R.id.signupbutton);

        msignupbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final String fullname = mfullname.getText().toString();
                final String username = musername.getText().toString();
                final String email = memail.getText().toString().trim();
                String password = mpassword.getText().toString().trim();
                String Repassword = mRepassword.getText().toString().trim();

                if (TextUtils.isEmpty(fullname)) {
                    mfullname.setError("Please Enter your Full Name");
                    return;
                }
                if (TextUtils.isEmpty(username)) {
                    musername.setError("Please Enter your User name");
                    return;
                }
                if (TextUtils.isEmpty(email)) {
                    memail.setError("Please Enter your Email");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    mpassword.setError("Please Enter The Password");
                    return;
                }
                if (TextUtils.isEmpty(Repassword)) {
                    mRepassword.setError("Please Enter Confirm Password ");
                    return;
                }

                if (password.length() <= 8) {
                    mpassword.setError("Password must be 8 characters or more");
                    return;
                }
                if (Repassword.length() <= 8) {
                    mRepassword.setError("Password must be 8 characters or more");
                    return;
                }

                if (!password.equals(Repassword)) {
                    mRepassword.setError("Password Did not match");
                    return;
                }

                // Call the signUp method for Firebase Authentication
                signUp(email, password, fullname, username);

            }
        });

        msignin = findViewById(R.id.signin);
        msignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent1 = new Intent(SignUp.this, login.class);
                startActivity(intent1);
                finish();
            }
        });
    }


    private void signUp(String email, String password, String fullname, String username) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Registration successful
                        // Store additional user details including password in Firestore
                        storeUserDetails(firebaseAuth.getCurrentUser().getUid(), fullname, username, email, password);

                        // Redirect to the user's dashboard or main activity
                        Intent intent = new Intent(SignUp.this, MainActivity.class);
                        startActivity(intent);
                        finish(); // Finish the sign-up activity to prevent going back
                    } else {
                        // Registration failed
                        // Handle failure (e.g., display an error message)
                        Toast.makeText(SignUp.this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void storeUserDetails(String userId, String fullName, String userName, String email, String password) {
        // Create a User object with the details
        Map<String, Object> user = new HashMap<>();
        user.put("fullName", fullName);
        user.put("userName", userName);
        user.put("email", email);
        user.put("password", password);

        // Store the User object in the "users" collection using the userId as the document ID
        firestore.collection("users").document(userId).set(user)
                .addOnSuccessListener(aVoid -> {
                    // DocumentSnapshot added successfully
                    Toast.makeText(SignUp.this, "User details stored successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    // Handle failure (e.g., display an error message)
                    Toast.makeText(SignUp.this, "Failed to store user details", Toast.LENGTH_SHORT).show();
                });
    }
}
