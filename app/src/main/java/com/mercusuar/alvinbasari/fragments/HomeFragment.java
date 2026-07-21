package com.mercusuar.alvinbasari.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mercusuar.alvinbasari.CalculatorAngka;
import com.mercusuar.alvinbasari.KalkulatorGantiRugiPMHActivity;
import com.mercusuar.alvinbasari.KalkulatorProgrammerActivity;
import com.mercusuar.alvinbasari.KalkulatorWanprestasiActivity;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.ScrollingActivity;
import com.mercusuar.alvinbasari.UtsWajibActivity;
import com.mercusuar.alvinbasari.WarisActivity;
import com.mercusuar.alvinbasari.dataPribadi;
import com.mercusuar.alvinbasari.follower;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Button 1: Navigate to Data Pribadi
        view.findViewById(R.id.btn_program_1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), dataPribadi.class);
                startActivity(intent);
            }
        });

        // Button 2: Navigate to Kalkulator Programmer
        view.findViewById(R.id.btn_program_2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), KalkulatorProgrammerActivity.class);
                startActivity(intent);
            }
        });

        // Button 4: Navigate to Calculator
        view.findViewById(R.id.btn_program_4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), CalculatorAngka.class);
                startActivity(intent);
            }
        });

        // Button 5: Navigate to Follower
        view.findViewById(R.id.btn_program_5).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), follower.class);
                startActivity(intent);
            }
        });

        /*
        // Button 6: Developer Profile (Used to be Profile)
        // Since we have a dedicated User Profile in Bottom Nav, this can stay as Developer Profile
        // or navigate to a specialized developer page.
         */
        view.findViewById(R.id.btn_program_6).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 Intent intent = new Intent(getActivity(), UtsWajibActivity.class);
                 startActivity(intent);
            }
        });

        // Button 7: Navigate to Waris Calculator
        view.findViewById(R.id.btn_program_7).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), WarisActivity.class);
                startActivity(intent);
            }
        });

        // Button 8: Navigate to Kalkulator Wanprestasi
        view.findViewById(R.id.btn_program_8).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), KalkulatorWanprestasiActivity.class);
                startActivity(intent);
            }
        });

        // Button 9: Navigate to Kalkulator Ganti Rugi PMH
        view.findViewById(R.id.btn_program_9).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), KalkulatorGantiRugiPMHActivity.class);
                startActivity(intent);
            }
        });

        // Button 10: Navigate to Hukum Pidana (Scrolling Activity)
        view.findViewById(R.id.btn_program_10).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ScrollingActivity.class);
                startActivity(intent);
            }
        });
        
        // Button 11: Navigate to Surat Gugatan
        view.findViewById(R.id.btn_program_11).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), com.mercusuar.alvinbasari.lawsuit.LawsuitActivity.class);
                startActivity(intent);
            }
        });

        // Button 12: Navigate to Menu Resep (Featured Card)
        view.findViewById(R.id.btn_program_12).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), com.mercusuar.alvinbasari.recipe.RecipeMenuActivity.class);
                startActivity(intent);
            }
        });

        return view;
    }
}
