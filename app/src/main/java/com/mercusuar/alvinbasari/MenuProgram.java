package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuProgram extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_program);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Button 1: Navigate to Data Pribadi
        findViewById(R.id.btn_program_1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, dataPribadi.class);
                startActivity(intent);
            }
        });
        
        // Button 2: Navigate to Scrolling Activity
        findViewById(R.id.btn_program_2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, ScrollingActivity.class);
                startActivity(intent);
            }
        });
        
        // Button 3: Navigate to WebView
        findViewById(R.id.btn_program_3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, tampilanWeb.class);
                startActivity(intent);
            }
        });

        // Button 4: Navigate to Calculator
        findViewById(R.id.btn_program_4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, CalculatorAngka.class);
                startActivity(intent);
            }
        });

        // Button 5: Navigate to Follower
        findViewById(R.id.btn_program_5).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, follower.class);
                startActivity(intent);
            }
        });
        
        // Button 6: Navigate to UTS WAJIB
        findViewById(R.id.btn_program_6).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, UtsWajibActivity.class);
                startActivity(intent);
            }
        });

        // Button 7: Navigate to Waris Calculator
        findViewById(R.id.btn_program_7).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, WarisActivity.class);
                startActivity(intent);
            }
        });

        // Button 8: Navigate to Kalkulator Wanprestasi
        findViewById(R.id.btn_program_8).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, KalkulatorWanprestasiActivity.class);
                startActivity(intent);
            }
        });

        // Button 9: Navigate to Kalkulator Ganti Rugi PMH
        findViewById(R.id.btn_program_9).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, KalkulatorGantiRugiPMHActivity.class);
                startActivity(intent);
            }
        });

        // Button 10: Navigate to Kalkulator Programmer
        findViewById(R.id.btn_program_10).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, KalkulatorProgrammerActivity.class);
                startActivity(intent);
            }
        });

        // Button 11: Navigate to Cari Resep
        findViewById(R.id.btn_program_11).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuProgram.this, RecipeFinderActivity.class);
                startActivity(intent);
            }
        });
        

        

    }
}