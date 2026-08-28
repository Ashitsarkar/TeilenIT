package com.teilenit.teilenit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Support extends AppCompatActivity {
    EditText name, email, message;
    androidx.constraintlayout.widget.ConstraintLayout call_us,email_us;
    private Toolbar toolbar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Set up the toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);


        // Set the theme to a light theme
        setTheme(R.style.AppTheme);
        call_us=findViewById(R.id.call_us);
        email_us=findViewById(R.id.email_us);
        call_us.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:+91 1234567890"));
                //for choosing dialer app
                Intent chooser = Intent.createChooser(intent, "Choose a dialer app");
                if (intent.resolveActivity(getPackageManager()) != null) {startActivity(chooser);}
                else {Toast.makeText(Support.this, "No dialer app available", Toast.LENGTH_SHORT).show();}
//                startActivity(intent);
            }
        });
        email_us.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:teilenitofficial108@gmail.com"));
                // Create a chooser dialog to allow the user to select an email app
//                Intent chooser = Intent.createChooser(intent, "Choose an email app");
//                if (intent.resolveActivity(getPackageManager()) != null) {
//                    startActivity(chooser);
//                } else {
//                    Toast.makeText(Support.this, "No email app available", Toast.LENGTH_SHORT).show();
//                }
                startActivity(intent);

            }
        });


        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        message = findViewById(R.id.message);

        findViewById(R.id.send).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userName = name.getText().toString().trim();
                String userEmail = email.getText().toString().trim();
                String userMessage = message.getText().toString().trim();
                String url = "https://formspree.io/f/xknalyjg";

                // Check if any of the fields are empty
                if (userName.isEmpty() || userEmail.isEmpty() || userMessage.isEmpty()) {
                    Toast.makeText(Support.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else if (!isValidEmail(userEmail)) {
                    Toast.makeText(Support.this, "Invalid email format", Toast.LENGTH_SHORT).show();
                } else {
                    StringRequest request = new StringRequest(Request.Method.POST, url,
                            response -> Toast.makeText(Support.this, "Message sent successfully", Toast.LENGTH_SHORT).show(),
                            error -> Toast.makeText(Support.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
                        protected Map<String, String> getParams() {
                            Map<String, String> params = new HashMap<>();
                            params.put("name", userName);
                            params.put("email", userEmail);
                            params.put("message", userMessage);
                            return params;
                        }
                    };

                    Volley.newRequestQueue(Support.this).add(request);
                }
            }
        });
    }

    private boolean isValidEmail(String email) {
        // Define a regular expression pattern for a valid email
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailPattern);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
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
