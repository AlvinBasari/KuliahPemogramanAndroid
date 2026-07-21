package com.mercusuar.alvinbasari;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// Fragment ini saya buat untuk menampilkan halaman "Biodata".
public class BiodataFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Di sini saya menghubungkan kelas Fragment ini dengan file layout-nya.
        return inflater.inflate(R.layout.fragment_biodata, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Cari ID Chip
        View chipWebsite = view.findViewById(R.id.chipWebsite);
        View chipGithub = view.findViewById(R.id.chipGithub);

        // Tambahkan fungsi klik untuk Website
        chipWebsite.setOnClickListener(v -> {
            String url = "https://basariitsolution.vercel.app/"; // Ganti URL sesuai kebutuhan
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });

        // Tambahkan fungsi klik untuk GitHub
        chipGithub.setOnClickListener(v -> {
            String url = "https://github.com/AlvinBasari"; // Ganti URL sesuai kebutuhan
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });
    }
}