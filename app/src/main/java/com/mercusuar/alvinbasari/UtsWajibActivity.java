package com.mercusuar.alvinbasari;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Ini adalah Activity utama yang saya buat untuk menampung Fragment profil
// dan mengatur logika navigasi geser (swipe) dan tekan (tap).
public class UtsWajibActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uts_wajib);

        // Saya inisialisasi komponen UI dari layout.
        viewPager = findViewById(R.id.view_pager);
        bottomNavigationView = findViewById(R.id.nav_view);

        // Saya buat dan pasang adapter untuk ViewPager2.
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // SINKRONISASI 1: Saat halaman digeser, item di navigasi bawah ikut terpilih.
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        bottomNavigationView.setSelectedItemId(R.id.nav_biodata);
                        break;
                    case 1:
                        bottomNavigationView.setSelectedItemId(R.id.nav_pendidikan);
                        break;
                    case 2:
                        bottomNavigationView.setSelectedItemId(R.id.nav_cv);
                        break;
                }
            }
        });

        // SINKRONISASI 2: Saat item navigasi bawah ditekan, halaman ViewPager2 ikut berpindah.
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_biodata) {
                viewPager.setCurrentItem(0, true);
                return true;
            } else if (itemId == R.id.nav_pendidikan) {
                viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.nav_cv) {
                viewPager.setCurrentItem(2, true);
                return true;
            }
            return false;
        });
    }

    // Adapter ini saya buat untuk menyediakan fragment yang benar untuk setiap halaman ViewPager.
    private static class ViewPagerAdapter extends FragmentStateAdapter {
        public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        // Metode ini dipanggil untuk membuat Fragment pada posisi tertentu.
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new BiodataFragment();
                case 1:
                    return new PendidikanFragment();
                case 2:
                    return new CvFragment();
                default:
                    return new BiodataFragment(); // Halaman default jika posisi tidak valid.
            }
        }

        // Mengembalikan jumlah total halaman/fragment yang saya miliki.
        @Override
        public int getItemCount() {
            return 3;
        }
    }
}