package com.teilenit.teilenit;

import android.animation.LayoutTransition;
import android.os.Bundle;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class HelpFragment extends Fragment {

    private LinearLayout layout;
    private CardView[] cardViews;
    private TextView[] ansTextViews;
    private ImageView[] expandIcons;
    private ImageView[] collapseIcons;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_help, container, false);

        layout = v.findViewById(R.id.layout);
        layout.getLayoutTransition().enableTransitionType(LayoutTransition.CHANGING);

        // Initialize your CardView, ans TextView, expand icon, and collapse icon arrays
        cardViews = new CardView[]{
                v.findViewById(R.id.cardView1),
                v.findViewById(R.id.cardView2),
                v.findViewById(R.id.cardView3),
                v.findViewById(R.id.cardView4),
                v.findViewById(R.id.cardView5),
                v.findViewById(R.id.cardView6),
                v.findViewById(R.id.cardView7),
                v.findViewById(R.id.cardView8),
                v.findViewById(R.id.cardView9),
                v.findViewById(R.id.cardView10),
                // Add more card views as needed
        };

        ansTextViews = new TextView[]{
                v.findViewById(R.id.ans1),
                v.findViewById(R.id.ans2),
                v.findViewById(R.id.ans3),
                v.findViewById(R.id.ans4),
                v.findViewById(R.id.ans5),
                v.findViewById(R.id.ans6),
                v.findViewById(R.id.ans7),
                v.findViewById(R.id.ans8),
                v.findViewById(R.id.ans9),
                v.findViewById(R.id.ans10),
                // Add more ans TextViews as needed
        };

        expandIcons = new ImageView[]{
                v.findViewById(R.id.expand_icon),
                v.findViewById(R.id.expand_icon1),
                v.findViewById(R.id.expand_icon2),
                v.findViewById(R.id.expand_icon3),
                v.findViewById(R.id.expand_icon4),
                v.findViewById(R.id.expand_icon5),
                v.findViewById(R.id.expand_icon6),
                v.findViewById(R.id.expand_icon7),
                v.findViewById(R.id.expand_icon8),
                v.findViewById(R.id.expand_icon9),
                // Add more expand icons as needed
        };

        collapseIcons = new ImageView[]{
                v.findViewById(R.id.collapse_icon),
                v.findViewById(R.id.collapse_icon1),
                v.findViewById(R.id.collapse_icon2),
                v.findViewById(R.id.collapse_icon3),
                v.findViewById(R.id.collapse_icon4),
                v.findViewById(R.id.collapse_icon5),
                v.findViewById(R.id.collapse_icon6),
                v.findViewById(R.id.collapse_icon7),
                v.findViewById(R.id.collapse_icon8),
                v.findViewById(R.id.collapse_icon9),
                // Add more collapse icons as needed
        };

        // Set click listeners for each CardView
        for (int i = 0; i < cardViews.length; i++) {
            final int index = i; // Create a final variable to use in the click listener
            cardViews[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    toggleAnsVisibility(index);
                }
            });
        }

        return v;
    }

    // Function to toggle ans TextView visibility
    private void toggleAnsVisibility(int index) {
        TextView ans = ansTextViews[index];
        ImageView expandIcon = expandIcons[index];
        ImageView collapseIcon = collapseIcons[index];

        if (ans.getVisibility() == View.GONE) {
            ans.setVisibility(View.VISIBLE);
            expandIcon.setVisibility(View.GONE);
            collapseIcon.setVisibility(View.VISIBLE);
            TransitionManager.beginDelayedTransition(layout, new AutoTransition());
        } else {
            ans.setVisibility(View.GONE);
            expandIcon.setVisibility(View.VISIBLE);
            collapseIcon.setVisibility(View.GONE);
            TransitionManager.beginDelayedTransition(layout, new AutoTransition());
        }
    }
}
