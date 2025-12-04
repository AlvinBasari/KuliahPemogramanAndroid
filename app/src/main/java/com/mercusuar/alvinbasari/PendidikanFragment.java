package com.mercusuar.alvinbasari;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

// Fragment ini saya buat untuk menampilkan halaman "Riwayat Pendidikan".
public class PendidikanFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Di sini saya menghubungkan kelas Fragment ini dengan file layout-nya.
        return inflater.inflate(R.layout.fragment_pendidikan, container, false);
    }
}