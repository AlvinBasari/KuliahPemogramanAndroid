package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.mercusuar.alvinbasari.R;

import com.mercusuar.alvinbasari.util.SessionManager; // Import SessionManager

public class LawsuitMenuFragment extends Fragment {

    private LawsuitViewModel viewModel;
    private View btnCreateLawsuit;
    private View btnViewHistory;
    private SessionManager sessionManager; // Add SessionManager

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lawsuit_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext()); // Initialize SessionManager
        viewModel = new ViewModelProvider(requireActivity()).get(LawsuitViewModel.class);

        btnCreateLawsuit = view.findViewById(R.id.btn_create_lawsuit);
        btnViewHistory = view.findViewById(R.id.btn_view_history);

        observeViewModel();

        btnCreateLawsuit.setOnClickListener(v -> {
            String token = sessionManager.getAuthToken();
            if (token == null) {
                Toast.makeText(getContext(), "Sesi tidak valid. Silakan login kembali.", Toast.LENGTH_LONG).show();
                return;
            }

            btnCreateLawsuit.setEnabled(false); // Nonaktifkan tombol untuk mencegah klik ganda
            btnViewHistory.setEnabled(false);
            viewModel.checkLawsuitLimit("Bearer " + token);
        });

        btnViewHistory.setOnClickListener(v -> {
            navigateToFragment(new LawsuitHistoryFragment());
        });
    }

    private void observeViewModel() {
        // Observer untuk hasil pengecekan limit
        viewModel.canCreateLawsuit.observe(getViewLifecycleOwner(), canCreate -> {
            if (canCreate != null) {
                if (canCreate) {
                    // Navigasi jika diizinkan. 
                    // Tombol akan tetap nonaktif karena kita meninggalkan fragment ini.
                    navigateToFragment(new Step1CaseTypeFragment());
                } else {
                    // Jika tidak diizinkan, aktifkan kembali tombol.
                    // Pesan error akan ditampilkan oleh observer di bawah.
                    btnCreateLawsuit.setEnabled(true);
                    btnViewHistory.setEnabled(true);
                }
                // Reset LiveData untuk mencegah trigger berulang saat kembali ke fragment ini
                viewModel.resetCanCreateLawsuitStatus();
            }
        });

        // Observer untuk pesan error dari pengecekan limit
        viewModel.limitCheckErrorMessage.observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                // Jika ada error (misal: limit tercapai), pastikan tombol aktif kembali
                btnCreateLawsuit.setEnabled(true);
                btnViewHistory.setEnabled(true);
                // Reset pesan error setelah ditampilkan
                viewModel.resetLimitCheckErrorMessage();
            }
        });
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null && isAdded()) {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();
        }
    }
}
