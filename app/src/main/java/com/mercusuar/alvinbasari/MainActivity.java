package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new android.os.Handler().postDelayed(
            new Runnable() {
                public void run() {
                    com.mercusuar.alvinbasari.util.SessionManager sessionManager = new com.mercusuar.alvinbasari.util.SessionManager(getApplicationContext());
                    Intent intent;
                    if (sessionManager.isLoggedIn()) {
                        intent = new Intent(MainActivity.this, MenuProgram.class);
                    } else {
                        intent = new Intent(MainActivity.this, LoginActivity.class);
                    }
                    startActivity(intent);
                    finish();
                }
            },
            1000
        );
    }
}
