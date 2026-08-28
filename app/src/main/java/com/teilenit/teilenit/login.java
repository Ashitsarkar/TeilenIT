package com.teilenit.teilenit;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class login extends AppCompatActivity {

    EditText memail, mpassword;
    MaterialButton msigninbutton;
    TextView msignup;
    TextView mforgotpassword;

    // Firebase Authentication
    private FirebaseAuth firebaseAuth;

    // Maximum number of login attempts
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    // Lockout period in milliseconds (30 minutes)
    private static final long LOCKOUT_PERIOD = 30 * 60 * 1000;

    // Timestamp of the last failed login attempt
    private long lastFailedLoginTimestamp = 0;

    // Number of consecutive failed login attempts
    private int failedLoginAttempts = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Set the theme to a light theme
        setTheme(R.style.AppTheme);

        memail = findViewById(R.id.email);
        mpassword = findViewById(R.id.password);
        msigninbutton = findViewById(R.id.siginbutton);

        msigninbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final String email = memail.getText().toString().trim();
                String password = mpassword.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    memail.setError("Please Enter your Email");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    mpassword.setError("Please Enter The Password");
                    return;
                }
                if (password.length() <= 8) {
                    mpassword.setError("Password must be 8 characters or more");
                    return;
                }

                // Call the signIn method for Firebase Authentication
                signIn(email, password);
            }
        });

        msignup = findViewById(R.id.signup);
        msignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(login.this, SignUp.class);
                startActivity(intent);
                finish();
            }
        });

        mforgotpassword = findViewById(R.id.forgotpassword);
        mforgotpassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent1 = new Intent(login.this, ForgotPassword.class);
                startActivity(intent1);
                finish();
            }
        });
    }

    private void signIn(String email, String password) {
        // Check if the account is currently locked due to too many failed attempts
        if (isAccountLocked()) {
            // Display a message indicating that the account is locked
            memail.setError("Account locked. Please try again later.");
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Successful login
                        // Redirect to the user's dashboard or main activity
                        Intent intent = new Intent(login.this, MainActivity.class);
                        startActivity(intent);
                        finish(); // Finish the login activity to prevent going back
                    } else {
                        // Email or password is incorrect
                        memail.setError("Email or password is incorrect");
                        // Increment the failed login attempts counter
                        failedLoginAttempts++;
                        // Update the timestamp of the last failed login attempt
                        lastFailedLoginTimestamp = System.currentTimeMillis();

                        // Check if the maximum number of login attempts has been reached
                        if (failedLoginAttempts >= MAX_LOGIN_ATTEMPTS) {
                            // Lock the account for the specified lockout period
                            lockAccount();
                        }
                    }
                });
    }

    private boolean isAccountLocked() {
        // Check if the account is locked based on the lockout period
        return (failedLoginAttempts >= MAX_LOGIN_ATTEMPTS) &&
                (System.currentTimeMillis() - lastFailedLoginTimestamp < LOCKOUT_PERIOD);
    }

    private void lockAccount() {
        // Display a message indicating that the account is locked
        memail.setError("Account locked. Please try again later.");

        // Disable the login button to prevent further attempts during lockout
        msigninbutton.setEnabled(false);

        // Use a Handler to re-enable the login button after the lockout period
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Reset failed login attempts and timestamp
                failedLoginAttempts = 0;
                lastFailedLoginTimestamp = 0;

                // Re-enable the login button
                msigninbutton.setEnabled(true);
            }
        }, LOCKOUT_PERIOD);
    }
}
