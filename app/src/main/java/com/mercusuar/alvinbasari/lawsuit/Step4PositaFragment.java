package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mercusuar.alvinbasari.R;

/**
 * Step 4: Posita (Grounds) Fragment.
 * Collects the grounds/basis of the lawsuit.
 */
public class Step4PositaFragment extends Fragment {

    private static final int MIN_POSITA_LENGTH = 50;
    
    private LawsuitFormViewModel formViewModel;
    
    private TextInputEditText etPosita;
    private MaterialButton btnBack;
    private MaterialButton btnNext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step4_posita, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        formViewModel = new ViewModelProvider(requireActivity()).get(LawsuitFormViewModel.class);

        // Initialize views
        etPosita = view.findViewById(R.id.et_posita);
        btnBack = view.findViewById(R.id.btn_back);
        btnNext = view.findViewById(R.id.btn_next);

        // Setup Hint Toggle
        View hintHeader = view.findViewById(R.id.hint_header);
        View hintContent = view.findViewById(R.id.hint_content);
        android.widget.ImageView arrow = view.findViewById(R.id.img_hint_arrow);
        if (hintHeader != null && hintContent != null) {
            hintHeader.setOnClickListener(v -> {
                if (hintContent.getVisibility() == View.VISIBLE) {
                    hintContent.setVisibility(View.GONE);
                    arrow.animate().rotation(0).setDuration(200).start();
                } else {
                    hintContent.setVisibility(View.VISIBLE);
                    arrow.animate().rotation(180).setDuration(200).start();
                }
            });
        }

        restoreFormData();
        setupTextWatcher();
        setupListeners();
        updateNextButtonState();
    }

    private void restoreFormData() {
        String posita = formViewModel.posita.getValue();
        if (posita != null) {
            etPosita.setText(posita);
        }
    }

    private void setupTextWatcher() {
        etPosita.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateNextButtonState();
            }
        });
    }

    private void updateNextButtonState() {
        String posita = getText(etPosita);
        btnNext.setEnabled(posita.length() >= MIN_POSITA_LENGTH);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setupListeners() {
        // Back button
        btnBack.setOnClickListener(v -> {
            saveFormData();
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // Next button
        btnNext.setOnClickListener(v -> {
            if (validateForm()) {
                saveFormData();
                navigateToNext();
            }
        });
    }

    private void saveFormData() {
        formViewModel.setPosita(getText(etPosita));
    }

    private boolean validateForm() {
        String posita = getText(etPosita);

        if (posita.isEmpty()) {
            etPosita.setError("Posita wajib diisi");
            etPosita.requestFocus();
            return false;
        }

        if (posita.length() < MIN_POSITA_LENGTH) {
            etPosita.setError("Posita terlalu singkat (minimal " + MIN_POSITA_LENGTH + " karakter)");
            etPosita.requestFocus();
            return false;
        }

        return true;
    }

    private void navigateToNext() {
        if (getActivity() != null && isAdded()) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new Step5PetitumFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }
}
