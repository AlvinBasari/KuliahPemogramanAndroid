package com.mercusuar.alvinbasari;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import com.google.android.material.card.MaterialCardView;

public class follower extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_follower);

        MaterialCardView btnFB = findViewById(R.id.btnfb);
        btnFB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Uri uri = Uri.parse("https://www.facebook.com/share/1AqYgUPgw9/");
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(i);
            }
        });

        MaterialCardView btnIG = findViewById(R.id.btnig);
        btnIG.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Uri uri = Uri.parse("https://www.instagram.com/alvin_basari?igsh=MW42YnlwaXUyancycA==");
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(i);
            }
        });

        MaterialCardView btnTwit = findViewById(R.id.btntwitter);
        btnTwit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Uri uri = Uri.parse("https://x.com/Alvin_Basari?t=gF8YCqwPVdSUq0Rk3BYPuA&s=09");
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(i);
            }
        });
    }
}