package com.teilenit.teilenit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


public class ContentFragment extends Fragment {
    private androidx.cardview.widget.CardView c1,c2,c3,c4,c5,c6,c7,c8,c9,c10,c11,c12,c13,c14,c15,c16,c17,c18,c19,c20,c21,c22,c23,c24;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v=inflater.inflate(R.layout.fragment_content, container, false);
        c1=v.findViewById(R.id.c1);c2=v.findViewById(R.id.c2);c3=v.findViewById(R.id.c3);c4=v.findViewById(R.id.c4);
        c5=v.findViewById(R.id.c5);c6=v.findViewById(R.id.c6);c7=v.findViewById(R.id.c7);c8=v.findViewById(R.id.c8);
        c9=v.findViewById(R.id.c9);c9=v.findViewById(R.id.c9);c10=v.findViewById(R.id.c10);c11=v.findViewById(R.id.c11);
        c12=v.findViewById(R.id.c12);c13=v.findViewById(R.id.c13);c14=v.findViewById(R.id.c14);c15=v.findViewById(R.id.c15);
        c16=v.findViewById(R.id.c16);c17=v.findViewById(R.id.c17);c18=v.findViewById(R.id.c18);c19=v.findViewById(R.id.c19);
        c20=v.findViewById(R.id.c20);c21=v.findViewById(R.id.c21);c22=v.findViewById(R.id.c22);c23=v.findViewById(R.id.c23);
        c24=v.findViewById(R.id.c24);


        c1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/html.html");}
        });
        c2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/css.html");}
        });
        c3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/javascript.html");}
        });
        c4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/python.html");}
        });
        c5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/c.html");}
        });
        c6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/java.html");}
        });
        c7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/php.html");}
        });
        c8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/sql.html");}
        });
        c9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/dbms.html");}
        });
        c10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/big data.html");}
        });
        c11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/data visualisation.html");}
        });
        c12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/Data analysis.html");}
        });
        c13.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/data science.html");}
        });
        c14.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/cloud computing.html");}
        });
        c15.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/computer vision.html");}
        });
        c16.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/ml.html");}
        });
        c17.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/natural language.html");}
        });
        c18.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/Cybersecurity.html");}
        });
        c19.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/ethical hacking.html");}
        });
        c20.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/web desing.html");}
        });
        c21.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/ai.html");}
        });
        c22.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/Computer Graphics.html");}
        });
        c23.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/IOT.html");}
        });
        c24.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/cn.html");}
        });

        return v;
    }

    private void gotoUrl(String s) {
        Uri uri=Uri.parse(s);
        startActivity(new Intent(Intent.ACTION_VIEW,uri));
    }
}