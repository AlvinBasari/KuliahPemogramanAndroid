package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.mercusuar.alvinbasari.R;

/**
 * Step 1: Case Type Selection Fragment.
 * Allows user to select the type of lawsuit case which determines jurisdiction rules.
 */
public class Step1CaseTypeFragment extends Fragment {

    public static final String CASE_TYPE_PERDATA_MURNI = "perdata_murni";
    public static final String CASE_TYPE_WARIS = "waris";
    public static final String CASE_TYPE_PERTANAHAN = "pertanahan";
    public static final String CASE_TYPE_PEMISAHAN = "pemisahan";

    private LawsuitFormViewModel formViewModel;
    private String selectedCaseType = null;

    private CardView cardPerdataMurni, cardWaris, cardPertanahan, cardPemisahan;
    private MaterialButton btnBack, btnNext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step1_case_type, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        formViewModel = new ViewModelProvider(requireActivity()).get(LawsuitFormViewModel.class);

        // Initialize views
        cardPerdataMurni = view.findViewById(R.id.card_perdata_murni);
        cardWaris = view.findViewById(R.id.card_waris);
        cardPertanahan = view.findViewById(R.id.card_pertanahan);
        cardPemisahan = view.findViewById(R.id.card_pemisahan);
        btnBack = view.findViewById(R.id.btn_back);
        btnNext = view.findViewById(R.id.btn_next);

        // Restore previous selection if any
        String previousCaseType = formViewModel.caseType.getValue();
        if (previousCaseType != null) {
            selectedCaseType = previousCaseType;
            updateCardSelection();
            btnNext.setEnabled(true);
        }

        // Set up card click listeners
        cardPerdataMurni.setOnClickListener(v -> selectCaseType(CASE_TYPE_PERDATA_MURNI));
        cardWaris.setOnClickListener(v -> selectCaseType(CASE_TYPE_WARIS));
        cardPertanahan.setOnClickListener(v -> selectCaseType(CASE_TYPE_PERTANAHAN));
        cardPemisahan.setOnClickListener(v -> selectCaseType(CASE_TYPE_PEMISAHAN));
        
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

        // Back button - go back to menu
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // Next button - validate and proceed
        btnNext.setOnClickListener(v -> {
            if (selectedCaseType == null) {
                Toast.makeText(getContext(), "Pilih jenis kasus terlebih dahulu", Toast.LENGTH_SHORT).show();
                return;
            }
            formViewModel.setCaseType(selectedCaseType);
            navigateToNext();
        });
    }

    private void selectCaseType(String caseType) {
        selectedCaseType = caseType;
        updateCardSelection();
        btnNext.setEnabled(true);
    }

    private void updateCardSelection() {
        // Reset all cards
        int defaultColor = android.graphics.Color.parseColor("#F5F5F5");
        cardPerdataMurni.setCardBackgroundColor(defaultColor);
        cardWaris.setCardBackgroundColor(defaultColor);
        cardPertanahan.setCardBackgroundColor(defaultColor);
        cardPemisahan.setCardBackgroundColor(defaultColor);

        // Highlight selected card
        int selectedColor = getResources().getColor(R.color.colorPrimaryDark);
        int alpha = 30; // Light tint
        int selectedBgColor = (selectedColor & 0x00FFFFFF) | (alpha << 24);

        switch (selectedCaseType) {
            case CASE_TYPE_PERDATA_MURNI:
                cardPerdataMurni.setCardBackgroundColor(selectedBgColor);
                break;
            case CASE_TYPE_WARIS:
                cardWaris.setCardBackgroundColor(selectedBgColor);
                break;
            case CASE_TYPE_PERTANAHAN:
                cardPertanahan.setCardBackgroundColor(selectedBgColor);
                break;
            case CASE_TYPE_PEMISAHAN:
                cardPemisahan.setCardBackgroundColor(selectedBgColor);
                break;
        }
    }

    private void navigateToNext() {
        if (getActivity() != null && isAdded()) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new Step2JurisdictionFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }
}
