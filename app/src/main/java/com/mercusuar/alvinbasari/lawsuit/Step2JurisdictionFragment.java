package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.lawsuit.data.Court;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 2: Jurisdiction Selection Fragment.
 * Allows user to select the court based on case type (domicile/location).
 */
public class Step2JurisdictionFragment extends Fragment {

    private LawsuitFormViewModel formViewModel;
    private Spinner spinnerCourt;
    private TextView tvStepTitle;
    private TextView tvLocationLabel;
    private TextView tvCourtAddress;
    private CheckBox cbUseOwnDomicile;
    private CardView cardUseOwnDomicile;
    private ProgressBar progressLoading;
    private MaterialButton btnBack;
    private MaterialButton btnNext;
    
    private TextView tvHintTitle;
    private TextView tvHintDetail;

    private List<Court> courtsList = new ArrayList<>();
    private boolean courtSelected = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step2_jurisdiction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        formViewModel = new ViewModelProvider(requireActivity()).get(LawsuitFormViewModel.class);

        // Initialize views
        spinnerCourt = view.findViewById(R.id.spinner_court);
        tvStepTitle = view.findViewById(R.id.tv_step_title);
        tvLocationLabel = view.findViewById(R.id.tv_location_label);
        tvCourtAddress = view.findViewById(R.id.tv_court_address);
        cbUseOwnDomicile = view.findViewById(R.id.cb_use_own_domicile);
        cardUseOwnDomicile = view.findViewById(R.id.card_use_own_domicile);
        progressLoading = view.findViewById(R.id.progress_loading);
        btnBack = view.findViewById(R.id.btn_back);
        btnNext = view.findViewById(R.id.btn_next);
        
        tvHintTitle = view.findViewById(R.id.tv_hint_title);
        tvHintDetail = view.findViewById(R.id.tv_hint_detail);

        setupUI();
        setupObservers();
        
        // Setup Hint Toggle
        View hintHeader = view.findViewById(R.id.hint_header);
        View hintContent = view.findViewById(R.id.hint_content);
        android.widget.ImageView arrow = view.findViewById(R.id.img_hint_arrow);
        
        hintHeader.setOnClickListener(v -> {
            if (hintContent.getVisibility() == View.VISIBLE) {
                hintContent.setVisibility(View.GONE);
                arrow.animate().rotation(0).setDuration(200).start();
            } else {
                hintContent.setVisibility(View.VISIBLE);
                arrow.animate().rotation(180).setDuration(200).start();
            }
        });
        
        setupListeners();

        // Fetch courts from server
        formViewModel.fetchCourts();
    }

    private void setupUI() {
        // Update title and description based on case type
        tvStepTitle.setText(formViewModel.getJurisdictionLabel());
        
        // Update location label
        String caseType = formViewModel.caseType.getValue();
        if (caseType != null) {
            switch (caseType) {
                case Step1CaseTypeFragment.CASE_TYPE_WARIS:
                    tvLocationLabel.setText("Pengadilan di lokasi rumah kematian pewaris");
                    break;
                case Step1CaseTypeFragment.CASE_TYPE_PERTANAHAN:
                    tvLocationLabel.setText("Pengadilan di lokasi tanah");
                    break;
                default:
                    tvLocationLabel.setText("Pengadilan di domisili tergugat");
                    break;
            }
        }

        // Show "use own domicile" option only for Perdata Murni
        if (formViewModel.shouldShowUseOwnDomicileOption()) {
            cardUseOwnDomicile.setVisibility(View.VISIBLE);
        } else {
            cardUseOwnDomicile.setVisibility(View.GONE);
        }

        // Restore previous selection if any
        Boolean useOwn = formViewModel.useOwnDomicile.getValue();
        cbUseOwnDomicile.setChecked(useOwn != null && useOwn);

        // Check if court was previously selected
        Court previousCourt = formViewModel.selectedCourt.getValue();
        if (previousCourt != null) {
            courtSelected = true;
            btnNext.setEnabled(true);
        }
    }

    private void setupObservers() {
        // Observe loading state
        formViewModel.isLoadingCourts.observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null && isLoading) {
                progressLoading.setVisibility(View.VISIBLE);
                spinnerCourt.setEnabled(false);
            } else {
                progressLoading.setVisibility(View.GONE);
                spinnerCourt.setEnabled(true);
            }
        });

        // Observe courts list
        formViewModel.courts.observe(getViewLifecycleOwner(), courts -> {
            if (courts != null && !courts.isEmpty()) {
                courtsList.clear();
                courtsList.addAll(courts);
                
                ArrayAdapter<Court> adapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        courtsList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCourt.setAdapter(adapter);

                // Restore previous selection if any
                Court previouslySelected = formViewModel.selectedCourt.getValue();
                if (previouslySelected != null) {
                    for (int i = 0; i < courtsList.size(); i++) {
                        if (courtsList.get(i).getId() == previouslySelected.getId()) {
                            spinnerCourt.setSelection(i);
                            break;
                        }
                    }
                }
            }
        });

        // Observe error
        formViewModel.courtsError.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        // Spinner selection listener
        spinnerCourt.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < courtsList.size()) {
                    Court selected = courtsList.get(position);
                    formViewModel.setSelectedCourt(selected);
                    courtSelected = true;
                    btnNext.setEnabled(true);
                    
                    // Show court address
                    if (selected.getAddress() != null && !selected.getAddress().isEmpty()) {
                        tvCourtAddress.setText(selected.getAddress());
                        tvCourtAddress.setVisibility(View.VISIBLE);
                    } else {
                        tvCourtAddress.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                tvCourtAddress.setVisibility(View.GONE);
                courtSelected = false;
                btnNext.setEnabled(false);
            }
        });

        // Checkbox listener for "use own domicile"
        cbUseOwnDomicile.setOnCheckedChangeListener((buttonView, isChecked) -> {
            formViewModel.setUseOwnDomicile(isChecked);
            
            // Update labels
            if (isChecked) {
                tvStepTitle.setText("Pilih Domisili Penggugat");
                tvLocationLabel.setText("Pengadilan di domisili penggugat");
                
                // Update Hint Dynamically
                if (tvHintTitle != null) tvHintTitle.setText("💡 Khusus: Tergugat Gaib (Tidak Diketahui)");
                if (tvHintDetail != null) tvHintDetail.setText("Karena tempat tinggal Lawan TIDAK DIKETAHUI, maka hukum memperbolehkan Anda menggugat di Pengadilan Negeri tempat tinggal ANDA sendiri (Penggugat).\n(Pasal 118 ayat 3 HIR).");
            } else {
                tvStepTitle.setText("Pilih Domisili Tergugat");
                tvLocationLabel.setText("Pengadilan di domisili tergugat");
                
                // Reset Hint to Default
                if (tvHintTitle != null) tvHintTitle.setText("Aturannya Sederhana:");
                if (tvHintDetail != null) tvHintDetail.setText("• Umum: Gugatlah di pengadilan wilayah tempat tinggal LAWAN Anda (Tergugat).\n• Kasus Tanah: Gugatlah di lokasi tanah tersebut berada.\n• Kasus Waris: Gugatlah di tempat tinggal terakhir Almarhum (Pewaris). \n\nSalah pilih lokasi bisa membuat gugatan Anda DITOLAK!");
            }
        });

        // Back button
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // Next button
        btnNext.setOnClickListener(v -> {
            if (validateSelection()) {
                navigateToNext();
            }
        });
    }

    private boolean validateSelection() {
        Court selected = formViewModel.selectedCourt.getValue();
        if (selected == null) {
            Toast.makeText(getContext(), "Harap pilih pengadilan", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void navigateToNext() {
        if (getActivity() != null && isAdded()) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new Step3PartiesFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }
}
