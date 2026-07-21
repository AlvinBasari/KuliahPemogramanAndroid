package com.mercusuar.alvinbasari.lawsuit;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.mercusuar.alvinbasari.lawsuit.data.Court;
import com.mercusuar.alvinbasari.lawsuit.data.CourtsResponse;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitRequest;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitResponse;
import com.mercusuar.alvinbasari.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Shared ViewModel for multi-step lawsuit form.
 * Maintains form state across all steps and handles API calls.
 */
public class LawsuitFormViewModel extends ViewModel {

    // Case Type
    private final MutableLiveData<String> _caseType = new MutableLiveData<>();
    public LiveData<String> caseType = _caseType;

    // Court/Jurisdiction
    private final MutableLiveData<Court> _selectedCourt = new MutableLiveData<>();
    public LiveData<Court> selectedCourt = _selectedCourt;

    private final MutableLiveData<Boolean> _useOwnDomicile = new MutableLiveData<>(false);
    public LiveData<Boolean> useOwnDomicile = _useOwnDomicile;

    // Courts List
    private final MutableLiveData<List<Court>> _courts = new MutableLiveData<>();
    public LiveData<List<Court>> courts = _courts;

    private final MutableLiveData<Boolean> _isLoadingCourts = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoadingCourts = _isLoadingCourts;

    private final MutableLiveData<String> _courtsError = new MutableLiveData<>();
    public LiveData<String> courtsError = _courtsError;

    // Plaintiff Data
    private final MutableLiveData<String> _plaintiffName = new MutableLiveData<>();
    public LiveData<String> plaintiffName = _plaintiffName;

    private final MutableLiveData<String> _plaintiffOccupation = new MutableLiveData<>();
    public LiveData<String> plaintiffOccupation = _plaintiffOccupation;

    private final MutableLiveData<String> _plaintiffAddress = new MutableLiveData<>();
    public LiveData<String> plaintiffAddress = _plaintiffAddress;

    // Defendant Data
    private final MutableLiveData<String> _defendantName = new MutableLiveData<>();
    public LiveData<String> defendantName = _defendantName;

    private final MutableLiveData<String> _defendantOccupation = new MutableLiveData<>();
    public LiveData<String> defendantOccupation = _defendantOccupation;

    private final MutableLiveData<String> _defendantAddress = new MutableLiveData<>();
    public LiveData<String> defendantAddress = _defendantAddress;

    // Deceased Data (For Waris)
    private final MutableLiveData<String> _deceasedName = new MutableLiveData<>();
    public LiveData<String> deceasedName = _deceasedName;

    // Lawsuit Content
    private final MutableLiveData<Boolean> _withProvision = new MutableLiveData<>(false);
    public LiveData<Boolean> withProvision = _withProvision;

    private final MutableLiveData<String> _posita = new MutableLiveData<>();
    public LiveData<String> posita = _posita;

    private final MutableLiveData<String> _petitumPrimary = new MutableLiveData<>();
    public LiveData<String> petitumPrimary = _petitumPrimary;

    private final MutableLiveData<String> _subsidiaryType = new MutableLiveData<>();
    public LiveData<String> subsidiaryType = _subsidiaryType;

    private final MutableLiveData<String> _subsidiaryDetail = new MutableLiveData<>();
    public LiveData<String> subsidiaryDetail = _subsidiaryDetail;

    // Submission State
    private final MutableLiveData<Boolean> _isSubmitting = new MutableLiveData<>(false);
    public LiveData<Boolean> isSubmitting = _isSubmitting;

    private final MutableLiveData<String> _submitError = new MutableLiveData<>();
    public LiveData<String> submitError = _submitError;

    private final MutableLiveData<String> _pdfUrl = new MutableLiveData<>();
    public LiveData<String> pdfUrl = _pdfUrl;

    private final MutableLiveData<Boolean> _submitSuccess = new MutableLiveData<>();
    public LiveData<Boolean> submitSuccess = _submitSuccess;

    // User ID (will be set from SessionManager)
    private Integer userId;

    // ==================== SETTERS ====================

    public void setCaseType(String caseType) {
        _caseType.setValue(caseType);
    }

    public void setSelectedCourt(Court court) {
        _selectedCourt.setValue(court);
    }

    public void setUseOwnDomicile(boolean use) {
        _useOwnDomicile.setValue(use);
    }

    public void setPlaintiffName(String name) {
        _plaintiffName.setValue(name);
    }

    public void setPlaintiffOccupation(String occupation) {
        _plaintiffOccupation.setValue(occupation);
    }

    public void setPlaintiffAddress(String address) {
        _plaintiffAddress.setValue(address);
    }

    public void setDefendantName(String name) {
        _defendantName.setValue(name);
    }

    public void setDefendantOccupation(String occupation) {
        _defendantOccupation.setValue(occupation);
    }

    public void setDefendantAddress(String address) {
        _defendantAddress.setValue(address);
    }

    public void setDeceasedName(String name) {
        _deceasedName.setValue(name);
    }

    public void setWithProvision(boolean withProvision) {
        _withProvision.setValue(withProvision);
    }

    public void setPosita(String posita) {
        _posita.setValue(posita);
    }

    public void setPetitumPrimary(String petitum) {
        _petitumPrimary.setValue(petitum);
    }

    public void setSubsidiaryType(String type) {
        _subsidiaryType.setValue(type);
    }

    public void setSubsidiaryDetail(String detail) {
        _subsidiaryDetail.setValue(detail);
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // ==================== API CALLS ====================

    public void fetchCourts() {
        _isLoadingCourts.setValue(true);
        _courtsError.setValue(null);

        RetrofitClient.getLawsuitApiService().getCourts().enqueue(new Callback<CourtsResponse>() {
            @Override
            public void onResponse(Call<CourtsResponse> call, Response<CourtsResponse> response) {
                _isLoadingCourts.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    _courts.setValue(response.body().getData());
                } else {
                    _courtsError.setValue("Gagal memuat daftar pengadilan");
                }
            }

            @Override
            public void onFailure(Call<CourtsResponse> call, Throwable t) {
                _isLoadingCourts.setValue(false);
                _courtsError.setValue("Error jaringan: " + t.getMessage());
            }
        });
    }

    public void submitLawsuit() {
        _isSubmitting.setValue(true);
        _submitError.setValue(null);
        _pdfUrl.setValue(null);
        _submitSuccess.setValue(false);

        LawsuitRequest request = buildLawsuitRequest();

        RetrofitClient.getLawsuitApiService().createLawsuit(request).enqueue(new Callback<LawsuitResponse>() {
            @Override
            public void onResponse(Call<LawsuitResponse> call, Response<LawsuitResponse> response) {
                _isSubmitting.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    LawsuitResponse lawsuitResponse = response.body();
                    if ("success".equals(lawsuitResponse.getStatus()) || "pending".equals(lawsuitResponse.getStatus())) {
                        _submitSuccess.setValue(true);
                        // PDF URL might be null if pending, which is expected now
                        if (lawsuitResponse.getData() != null) {
                            _pdfUrl.setValue(lawsuitResponse.getData().getPdfUrl());
                        }
                    } else {
                        _submitError.setValue(lawsuitResponse.getMessage());
                    }
                } else {
                    String errorMessage = "Terjadi error yang tidak diketahui.";
                    if (response.errorBody() != null) {
                        try {
                            String errorBodyString = response.errorBody().string();
                            com.google.gson.Gson gson = new com.google.gson.Gson();
                            LawsuitResponse errorResponse = gson.fromJson(errorBodyString, LawsuitResponse.class);
                            if (errorResponse != null && errorResponse.getMessage() != null) {
                                errorMessage = errorResponse.getMessage();
                            } else {
                                errorMessage = "Gagal memproses respons error. Kode: " + response.code();
                            }
                        } catch (Exception e) {
                            errorMessage = "Gagal membaca respons error. Kode: " + response.code();
                        }
                    }
                    _submitError.setValue(errorMessage);
                }
            }

            @Override
            public void onFailure(Call<LawsuitResponse> call, Throwable t) {
                _isSubmitting.setValue(false);
                _submitError.setValue("Error jaringan: " + t.getMessage());
            }
        });
    }

    private LawsuitRequest buildLawsuitRequest() {
        Court court = _selectedCourt.getValue();
        Integer courtId = court != null ? court.getId() : null;
        Boolean provision = _withProvision.getValue();

        return new LawsuitRequest(
                _plaintiffName.getValue(),
                _plaintiffOccupation.getValue(),
                _plaintiffAddress.getValue(),
                _defendantName.getValue(),
                _defendantOccupation.getValue(),
                _defendantAddress.getValue(),
                _deceasedName.getValue(),
                courtId,
                provision != null && provision,
                _posita.getValue(),
                _petitumPrimary.getValue(),
                _subsidiaryType.getValue(),
                _subsidiaryDetail.getValue(),
                userId,
                _caseType.getValue()
        );
    }

    // ==================== HELPERS ====================

    /**
     * Get the appropriate jurisdiction label based on case type.
     */
    public String getJurisdictionLabel() {
        String type = _caseType.getValue();
        if (type == null) return "Pilih Lokasi";

        Boolean useOwn = _useOwnDomicile.getValue();
        if (useOwn != null && useOwn && Step1CaseTypeFragment.CASE_TYPE_PERDATA_MURNI.equals(type)) {
            return "Pilih Domisili Penggugat";
        }

        switch (type) {
            case Step1CaseTypeFragment.CASE_TYPE_WARIS:
                return "Pilih Rumah Kematian Pewaris";
            case Step1CaseTypeFragment.CASE_TYPE_PERTANAHAN:
                return "Pilih Lokasi Tanah";
            case Step1CaseTypeFragment.CASE_TYPE_PERDATA_MURNI:
            case Step1CaseTypeFragment.CASE_TYPE_PEMISAHAN:
            default:
                return "Pilih Domisili Tergugat";
        }
    }

    /**
     * Get the jurisdiction description based on case type.
     */
    public String getJurisdictionDescription() {
        String type = _caseType.getValue();
        if (type == null) return "";

        Boolean useOwn = _useOwnDomicile.getValue();
        if (useOwn != null && useOwn && Step1CaseTypeFragment.CASE_TYPE_PERDATA_MURNI.equals(type)) {
            return "Pengadilan Negeri yang akan menangani gugatan ditentukan berdasarkan domisili penggugat karena domisili tergugat tidak diketahui.";
        }

        switch (type) {
            case Step1CaseTypeFragment.CASE_TYPE_WARIS:
                return "Pengadilan Negeri yang akan menangani gugatan ditentukan berdasarkan tempat tinggal terakhir pewaris saat meninggal.";
            case Step1CaseTypeFragment.CASE_TYPE_PERTANAHAN:
                return "Pengadilan Negeri yang akan menangani gugatan ditentukan berdasarkan lokasi tanah yang disengketakan.";
            case Step1CaseTypeFragment.CASE_TYPE_PERDATA_MURNI:
            case Step1CaseTypeFragment.CASE_TYPE_PEMISAHAN:
            default:
                return "Pengadilan Negeri yang akan menangani gugatan ditentukan berdasarkan domisili tergugat.";
        }
    }

    /**
     * Check if "use own domicile" option should be shown (only for Perdata Murni).
     */
    public boolean shouldShowUseOwnDomicileOption() {
        String type = _caseType.getValue();
        return Step1CaseTypeFragment.CASE_TYPE_PERDATA_MURNI.equals(type);
    }

    /**
     * Reset form state for new lawsuit.
     */
    public void resetFormState() {
        _caseType.setValue(null);
        _selectedCourt.setValue(null);
        _useOwnDomicile.setValue(false);
        _plaintiffName.setValue(null);
        _plaintiffOccupation.setValue(null);
        _plaintiffAddress.setValue(null);
        _defendantName.setValue(null);
        _defendantOccupation.setValue(null);
        _defendantAddress.setValue(null);
        _deceasedName.setValue(null);
        _withProvision.setValue(false);
        _posita.setValue(null);
        _petitumPrimary.setValue(null);
        _subsidiaryType.setValue(null);
        _subsidiaryDetail.setValue(null);
        _submitError.setValue(null);
        _pdfUrl.setValue(null);
        _submitSuccess.setValue(null);
    }

    public void onResultNavigationComplete() {
        _submitError.setValue(null);
        _pdfUrl.setValue(null);
        _submitSuccess.setValue(null);
    }
}
