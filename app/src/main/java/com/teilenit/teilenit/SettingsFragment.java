package com.teilenit.teilenit;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class SettingsFragment extends Fragment {
    private Button dashboard;

    private ImageView imageView2;
    private TextView signInText, usernameTextView;
    private androidx.constraintlayout.widget.ConstraintLayout support, about_us, feedback, overview, developers, terms_conditions, sign_in, download;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_settings, container, false);

        // Set up toolbar
        Toolbar toolbar = v.findViewById(R.id.toolbar);
        ((AppCompatActivity) requireActivity()).setSupportActionBar(toolbar);

        // Set toolbar title
        toolbar.setTitle("Settings");

        initializeViews(v);
        setOnClickListeners();
        imageView2.setOnClickListener(v1 -> startActivity(new Intent(getActivity(), ProfileActivity.class)));

        Button shareButton = v.findViewById(R.id.shareButton);
        shareButton.setOnClickListener(v12 -> shareApp());

        // Handle user authentication when the fragment is created
        handleUserAuthentication();

        return v;
    }

    private void initializeViews(View v) {
        imageView2 = v.findViewById(R.id.imageView2);
        sign_in = v.findViewById(R.id.signin);
        signInText = v.findViewById(R.id.textView4);
        usernameTextView = v.findViewById(R.id.textView12);
        about_us = v.findViewById(R.id.about_card);
        feedback = v.findViewById(R.id.feedback_card);
        download = v.findViewById(R.id.download_card);
        dashboard = v.findViewById(R.id.dashboardButton);
        overview = v.findViewById(R.id.overview_card);
        support = v.findViewById(R.id.support_card);
        developers = v.findViewById(R.id.devlopers_card);
        terms_conditions = v.findViewById(R.id.terms_conditions_card);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Handle user authentication when the fragment is resumed
        handleUserAuthentication();
    }

    private void handleUserAuthentication() {
        if (isUserLoggedInOrSignedUp()) {
            updateSignInText("Profile");
            // Display user data from Firestore when the user is logged in
            displayUserDataFromFirestore();
            sign_in.setOnClickListener(v12 -> startActivity(new Intent(getActivity(), ProfileActivity.class)));
        } else {
            updateSignInText("SignIn");
            sign_in.setOnClickListener(v13 -> startActivity(new Intent(getActivity(), login.class)));
        }
    }

    private void setOnClickListeners() {
        dashboard.setOnClickListener(v14 -> startActivity(new Intent(getActivity(), DashboardActivity.class)));
        about_us.setOnClickListener(v15 -> startActivity(new Intent(getActivity(), AboutActivity.class)));
        feedback.setOnClickListener(v16 -> startActivity(new Intent(getActivity(), FeedbackActivity.class)));
        download.setOnClickListener(v17 -> startActivity(new Intent(getActivity(), DownloadActivity.class)));
        overview.setOnClickListener(v18 -> startActivity(new Intent(getActivity(), OverviewActivity.class)));
        support.setOnClickListener(v19 -> startActivity(new Intent(getActivity(), Support.class)));
        developers.setOnClickListener(v110 -> startActivity(new Intent(getActivity(), DevelopersActivity.class)));
        terms_conditions.setOnClickListener(v111 -> startActivity(new Intent(getActivity(), TermsConditions.class)));
    }

    private boolean isUserLoggedInOrSignedUp() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        return user != null;
    }

    private void updateSignInText(String newText) {
        signInText.setText(newText);
    }

    private void displayUserDataFromFirestore() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            String userId = user.getUid();
            DocumentReference userRef = FirebaseFirestore.getInstance().collection("users").document(userId);

            userRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    String profilePictureUrl = task.getResult().getString("photoUrl");
                    if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                        Glide.with(this)
                                .load(profilePictureUrl)
                                .placeholder(R.drawable.user_photo)
                                .error(R.drawable.user_photo)
                                .transform(new CircleCrop())
                                .into(imageView2);
                    }

                    String username = task.getResult().getString("userName");
                    if (username != null && !username.isEmpty()) {
                        usernameTextView.setText(username);
                    }
                }
            });
        }
    }

    public void shareApp() {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Check out the amazing app! Teilen IT");
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, null));
    }
}
