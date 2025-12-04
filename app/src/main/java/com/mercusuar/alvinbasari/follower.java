package com.mercusuar.alvinbasari;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.LinearLayout; // Changed to LinearLayout

public class follower extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_follower);

        // Changed to LinearLayout
        LinearLayout btnFB = (LinearLayout) findViewById(R.id.btnfb);
        btnFB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Uri uri = Uri.parse("https://www.facebook.com/share/1AqYgUPgw9/");
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(i);
            }
        });

        // Changed to LinearLayout
        LinearLayout btnIG = (LinearLayout) findViewById(R.id.btnig);
        btnIG.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Uri uri = Uri.parse("https://www.instagram.com/alvin_basari?igsh=MW42YnlwaXUyancycA==");
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(i);
            }
        });

        // Changed to LinearLayout
        LinearLayout btnTwit = (LinearLayout) findViewById(R.id.btntwitter);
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
