package com.mercusuar.alvinbasari.lawsuit;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.util.SessionManager;

/**
 * Step 5: Petitum (Requests) Fragment.
 * Collects the primary and subsidiary requests.
 * This is the final step with submit button.
 */
public class Step5PetitumFragment extends Fragment {

    private static final int MIN_PETITUM_LENGTH = 20;

    private LawsuitFormViewModel formViewModel;
    private SessionManager sessionManager;
    
    private TextInputEditText etPetitumPrimary;
    private RadioGroup rgSubsidiaryType;
    private TextInputLayout tilPetitumSubsidiaryDetail;
    private TextInputEditText etPetitumSubsidiaryDetail;
    private ProgressBar progressBar;
    private MaterialButton btnBack;
    private MaterialButton btnSubmit;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step5_petitum, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        formViewModel = new ViewModelProvider(requireActivity()).get(LawsuitFormViewModel.class);
        sessionManager = new SessionManager(requireContext());

        // Initialize views
        etPetitumPrimary = view.findViewById(R.id.et_petitum_primary);
        rgSubsidiaryType = view.findViewById(R.id.rg_subsidiary_type);
        tilPetitumSubsidiaryDetail = view.findViewById(R.id.til_petitum_subsidiary_detail);
        etPetitumSubsidiaryDetail = view.findViewById(R.id.et_petitum_subsidiary_detail);
        progressBar = view.findViewById(R.id.progress_bar);
        btnBack = view.findViewById(R.id.btn_back);
        btnSubmit = view.findViewById(R.id.btn_submit);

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
        setupObservers();
        updateSubmitButtonState();
    }

    private void restoreFormData() {
        String petitumPrimary = formViewModel.petitumPrimary.getValue();
        if (petitumPrimary != null) {
            etPetitumPrimary.setText(petitumPrimary);
        }

        String subsidiaryType = formViewModel.subsidiaryType.getValue();
        if (subsidiaryType != null) {
            switch (subsidiaryType) {
                case "ex_aequo_et_bono":
                    rgSubsidiaryType.check(R.id.rb_subsidiary_default);
                    break;
                case "specific":
                    rgSubsidiaryType.check(R.id.rb_subsidiary_custom);
                    tilPetitumSubsidiaryDetail.setVisibility(View.VISIBLE);
                    break;
                default:
                    rgSubsidiaryType.check(R.id.rb_subsidiary_none);
                    break;
            }
        }

        String subsidiaryDetail = formViewModel.subsidiaryDetail.getValue();
        if (subsidiaryDetail != null) {
            etPetitumSubsidiaryDetail.setText(subsidiaryDetail);
        }
    }

    private void setupTextWatcher() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateSubmitButtonState();
            }
        };

        etPetitumPrimary.addTextChangedListener(textWatcher);
        etPetitumSubsidiaryDetail.addTextChangedListener(textWatcher);
    }

    private void updateSubmitButtonState() {
        String petitumPrimary = getText(etPetitumPrimary);
        boolean isValid = petitumPrimary.length() >= MIN_PETITUM_LENGTH;

        // If custom subsidiary is selected, also check that detail is not empty
        if (isValid && rgSubsidiaryType.getCheckedRadioButtonId() == R.id.rb_subsidiary_custom) {
            isValid = !getText(etPetitumSubsidiaryDetail).isEmpty();
        }

        btnSubmit.setEnabled(isValid);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setupListeners() {
        // Subsidiary type radio group listener
        rgSubsidiaryType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_subsidiary_custom) {
                tilPetitumSubsidiaryDetail.setVisibility(View.VISIBLE);
            } else {
                tilPetitumSubsidiaryDetail.setVisibility(View.GONE);
                etPetitumSubsidiaryDetail.setText("");
            }
            updateSubmitButtonState();
        });

        // Back button
        btnBack.setOnClickListener(v -> {
            saveFormData();
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // Submit button
        btnSubmit.setOnClickListener(v -> {
            if (validateForm()) {
                saveFormData();
                submitLawsuit();
            }
        });
    }

    private void setupObservers() {
        // Observe loading state
        formViewModel.isSubmitting.observe(getViewLifecycleOwner(), isSubmitting -> {
            if (isSubmitting != null && isSubmitting) {
                progressBar.setVisibility(View.VISIBLE);
                btnSubmit.setEnabled(false);
                btnBack.setEnabled(false);
            } else {
                progressBar.setVisibility(View.GONE);
                updateSubmitButtonState();
                btnBack.setEnabled(true);
            }
        });

        // Observe error
        formViewModel.submitError.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Intent intent = new Intent(getActivity(), com.mercusuar.alvinbasari.result.ResultActivity.class);
                intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_IS_SUCCESS, false);
                intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_MESSAGE, error);
                startActivity(intent);
                formViewModel.onResultNavigationComplete();
            }
        });

        // Observe success
        formViewModel.submitSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                String pdfUrl = formViewModel.pdfUrl.getValue();
                boolean isPending = pdfUrl == null || pdfUrl.isEmpty();
                
                Intent intent = new Intent(getActivity(), com.mercusuar.alvinbasari.result.ResultActivity.class);
                intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_IS_SUCCESS, true);
                
                if (isPending) {
                     intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_MESSAGE, 
                        "Gugatan berhasil dikirim. Menunggu verifikasi admin sebelum dokumen dapat diunduh.");
                } else {
                    intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_MESSAGE, 
                        "Surat gugatan berhasil dibuat dan siap untuk dilihat atau diunduh.");
                    intent.putExtra(com.mercusuar.alvinbasari.result.ResultActivity.EXTRA_PDF_URL, pdfUrl);
                }
                
                startActivity(intent);
                formViewModel.onResultNavigationComplete();
                
                // Reset form and go back to menu
                formViewModel.resetFormState();
                if (getActivity() != null) {
                    getActivity().finish();
                }
            }
        });
    }

    private void saveFormData() {
        formViewModel.setPetitumPrimary(getText(etPetitumPrimary));

        int checkedId = rgSubsidiaryType.getCheckedRadioButtonId();
        if (checkedId == R.id.rb_subsidiary_default) {
            formViewModel.setSubsidiaryType("ex_aequo_et_bono");
            formViewModel.setSubsidiaryDetail(null);
        } else if (checkedId == R.id.rb_subsidiary_custom) {
            formViewModel.setSubsidiaryType("specific");
            formViewModel.setSubsidiaryDetail(getText(etPetitumSubsidiaryDetail));
        } else {
            formViewModel.setSubsidiaryType(null);
            formViewModel.setSubsidiaryDetail(null);
        }
    }

    private boolean validateForm() {
        String petitumPrimary = getText(etPetitumPrimary);

        if (petitumPrimary.isEmpty()) {
            etPetitumPrimary.setError("Petitum primer wajib diisi");
            etPetitumPrimary.requestFocus();
            return false;
        }

        if (petitumPrimary.length() < MIN_PETITUM_LENGTH) {
            etPetitumPrimary.setError("Petitum primer terlalu singkat (minimal " + MIN_PETITUM_LENGTH + " karakter)");
            etPetitumPrimary.requestFocus();
            return false;
        }

        // Validate custom subsidiary if selected
        if (rgSubsidiaryType.getCheckedRadioButtonId() == R.id.rb_subsidiary_custom) {
            String subsidiaryDetail = getText(etPetitumSubsidiaryDetail);
            if (subsidiaryDetail.isEmpty()) {
                etPetitumSubsidiaryDetail.setError("Rincian tuntutan subsidair wajib diisi");
                etPetitumSubsidiaryDetail.requestFocus();
                return false;
            }
        }

        return true;
    }

    private void submitLawsuit() {
        // Set user ID from session
        String token = sessionManager.getAuthToken();
        if (token == null) {
            Toast.makeText(getContext(), "Sesi tidak valid. Silakan login kembali.", Toast.LENGTH_LONG).show();
            return;
        }

        // Get user ID from session and validate
        Integer userId = sessionManager.getUserId();
        if (userId == null || userId <= 0) {
            Toast.makeText(getContext(), "User ID tidak valid. Silakan login kembali.", Toast.LENGTH_LONG).show();
            return;
        }
        
        formViewModel.setUserId(userId);

        // Submit
        formViewModel.submitLawsuit();
    }
}
