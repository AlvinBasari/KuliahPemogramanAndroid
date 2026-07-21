package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitHistoryItem;

import java.util.ArrayList;
import java.util.List;

import com.mercusuar.alvinbasari.util.SessionManager; // Import SessionManager

public class LawsuitHistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private ProgressBar progressBar;
    private LawsuitViewModel viewModel;
    private LawsuitHistoryAdapter adapter;
    private SessionManager sessionManager; // Add SessionManager

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lawsuit_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext()); // Initialize SessionManager
        recyclerView = view.findViewById(R.id.recycler_view_history);
        textViewEmpty = view.findViewById(R.id.text_view_empty);
        progressBar = view.findViewById(R.id.progress_bar);

        viewModel = new ViewModelProvider(requireActivity()).get(LawsuitViewModel.class);

        adapter = new LawsuitHistoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        observeViewModel();

        // Get token and fetch history
        String token = sessionManager.getAuthToken();
        if (token != null) {
            viewModel.fetchLawsuitHistory("Bearer " + token);
        } else {
            Toast.makeText(getContext(), "Sesi tidak valid. Silakan login kembali.", Toast.LENGTH_LONG).show();
            textViewEmpty.setText("Gagal memuat riwayat: Sesi tidak ditemukan.");
            textViewEmpty.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
        }
    }

    private void observeViewModel() {
        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (isLoading) {
                recyclerView.setVisibility(View.GONE);
                textViewEmpty.setVisibility(View.GONE);
            }
        });

        viewModel.historyList.observe(getViewLifecycleOwner(), history -> {
            if (history != null && !history.isEmpty()) {
                adapter.setItems(history);
                recyclerView.setVisibility(View.VISIBLE);
                textViewEmpty.setVisibility(View.GONE);
            } else {
                adapter.setItems(new ArrayList<>()); // Clear adapter
                recyclerView.setVisibility(View.GONE);
                textViewEmpty.setVisibility(View.VISIBLE);
            }
        });

        viewModel.historyErrorMessage.observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}