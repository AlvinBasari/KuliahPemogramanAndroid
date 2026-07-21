package com.mercusuar.alvinbasari.lawsuit;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mercusuar.alvinbasari.R;

/**
 * Step 3: Parties Information Fragment.
 * Collects plaintiff and defendant information.
 */
public class Step3PartiesFragment extends Fragment {

    private LawsuitFormViewModel formViewModel;
    
    private TextInputEditText etPlaintiffName;
    private TextInputEditText etPlaintiffOccupation;
    private TextInputEditText etPlaintiffAddress;
    private TextInputEditText etDefendantName;
    private TextInputEditText etDefendantOccupation;
    private TextInputEditText etDefendantAddress;
    private TextInputEditText etDeceasedName; // NEW
    private View cardDeceased; // NEW
    private RadioGroup rgProvision;
    private MaterialButton btnBack;
    private MaterialButton btnNext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step3_parties, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        formViewModel = new ViewModelProvider(requireActivity()).get(LawsuitFormViewModel.class);

        // Initialize views
        etPlaintiffName = view.findViewById(R.id.et_plaintiff_name);
        etPlaintiffOccupation = view.findViewById(R.id.et_plaintiff_occupation);
        etPlaintiffAddress = view.findViewById(R.id.et_plaintiff_address);
        etDefendantName = view.findViewById(R.id.et_defendant_name);
        etDefendantOccupation = view.findViewById(R.id.et_defendant_occupation);
        etDefendantAddress = view.findViewById(R.id.et_defendant_address);
        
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

        etDeceasedName = view.findViewById(R.id.et_deceased_name); // NEW
        cardDeceased = view.findViewById(R.id.card_deceased); // NEW
        
        rgProvision = view.findViewById(R.id.rg_provision);
        btnBack = view.findViewById(R.id.btn_back);
        btnNext = view.findViewById(R.id.btn_next);

        setupCaseTypeLogic(); // NEW
        restoreFormData();
        setupTextWatchers();
        setupListeners();
        updateNextButtonState();
    }

    private void setupCaseTypeLogic() {
        String caseType = formViewModel.caseType.getValue();
        if (Step1CaseTypeFragment.CASE_TYPE_WARIS.equals(caseType)) {
            cardDeceased.setVisibility(View.VISIBLE);
        } else {
            cardDeceased.setVisibility(View.GONE);
        }
    }

    private void restoreFormData() {
        // Restore previous values if any
        String plaintiffName = formViewModel.plaintiffName.getValue();
        if (plaintiffName != null) etPlaintiffName.setText(plaintiffName);

        String plaintiffOccupation = formViewModel.plaintiffOccupation.getValue();
        if (plaintiffOccupation != null) etPlaintiffOccupation.setText(plaintiffOccupation);

        String plaintiffAddress = formViewModel.plaintiffAddress.getValue();
        if (plaintiffAddress != null) etPlaintiffAddress.setText(plaintiffAddress);

        String defendantName = formViewModel.defendantName.getValue();
        if (defendantName != null) etDefendantName.setText(defendantName);

        String defendantOccupation = formViewModel.defendantOccupation.getValue();
        if (defendantOccupation != null) etDefendantOccupation.setText(defendantOccupation);

        String defendantAddress = formViewModel.defendantAddress.getValue();
        if (defendantAddress != null) etDefendantAddress.setText(defendantAddress);

        // Restore Deceased Name
        String deceasedName = formViewModel.deceasedName.getValue();
        if (deceasedName != null) etDeceasedName.setText(deceasedName);

        Boolean withProvision = formViewModel.withProvision.getValue();
        if (withProvision != null && withProvision) {
            rgProvision.check(R.id.rb_provision_yes);
        } else {
            rgProvision.check(R.id.rb_provision_no);
        }
    }

    private void setupTextWatchers() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateNextButtonState();
            }
        };

        etPlaintiffName.addTextChangedListener(textWatcher);
        etPlaintiffOccupation.addTextChangedListener(textWatcher);
        etPlaintiffAddress.addTextChangedListener(textWatcher);
        etDefendantName.addTextChangedListener(textWatcher);
        etDefendantOccupation.addTextChangedListener(textWatcher);
        etDefendantAddress.addTextChangedListener(textWatcher);
        etDeceasedName.addTextChangedListener(textWatcher); // NEW
    }

    private void updateNextButtonState() {
        boolean isWaris = cardDeceased.getVisibility() == View.VISIBLE;
        
        boolean isValid = !getText(etPlaintiffName).isEmpty() &&
                         !getText(etPlaintiffOccupation).isEmpty() &&
                         !getText(etPlaintiffAddress).isEmpty() &&
                         !getText(etDefendantName).isEmpty() &&
                         !getText(etDefendantOccupation).isEmpty() &&
                         !getText(etDefendantAddress).isEmpty();
                         
        if (isWaris) {
            isValid = isValid && !getText(etDeceasedName).isEmpty();
        }
        
        btnNext.setEnabled(isValid);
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
        formViewModel.setPlaintiffName(getText(etPlaintiffName));
        formViewModel.setPlaintiffOccupation(getText(etPlaintiffOccupation));
        formViewModel.setPlaintiffAddress(getText(etPlaintiffAddress));
        formViewModel.setDefendantName(getText(etDefendantName));
        formViewModel.setDefendantOccupation(getText(etDefendantOccupation));
        formViewModel.setDefendantAddress(getText(etDefendantAddress));
        formViewModel.setDeceasedName(getText(etDeceasedName)); // NEW
        formViewModel.setWithProvision(rgProvision.getCheckedRadioButtonId() == R.id.rb_provision_yes);
    }

    private boolean validateForm() {
        if (getText(etPlaintiffName).isEmpty()) {
            etPlaintiffName.setError("Nama penggugat wajib diisi");
            etPlaintiffName.requestFocus();
            return false;
        }

        if (getText(etPlaintiffOccupation).isEmpty()) {
            etPlaintiffOccupation.setError("Pekerjaan penggugat wajib diisi");
            etPlaintiffOccupation.requestFocus();
            return false;
        }

        if (getText(etPlaintiffAddress).isEmpty()) {
            etPlaintiffAddress.setError("Alamat penggugat wajib diisi");
            etPlaintiffAddress.requestFocus();
            return false;
        }

        if (getText(etDefendantName).isEmpty()) {
            etDefendantName.setError("Nama tergugat wajib diisi");
            etDefendantName.requestFocus();
            return false;
        }

        if (getText(etDefendantOccupation).isEmpty()) {
            etDefendantOccupation.setError("Pekerjaan tergugat wajib diisi");
            etDefendantOccupation.requestFocus();
            return false;
        }

        if (getText(etDefendantAddress).isEmpty()) {
            etDefendantAddress.setError("Alamat tergugat wajib diisi");
            etDefendantAddress.requestFocus();
            return false;
        }
        
        // Validate Deceased Name if visible
        if (cardDeceased.getVisibility() == View.VISIBLE && getText(etDeceasedName).isEmpty()) {
            etDeceasedName.setError("Nama pewaris wajib diisi");
            etDeceasedName.requestFocus();
            return false;
        }

        return true;
    }

    private void navigateToNext() {
        if (getActivity() != null && isAdded()) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new Step4PositaFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }
}
