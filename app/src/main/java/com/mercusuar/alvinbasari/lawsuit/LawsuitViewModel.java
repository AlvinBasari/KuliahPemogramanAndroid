package com.mercusuar.alvinbasari.lawsuit;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitRequest;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitResponse;

import java.util.List; // ADDED THIS IMPORT
import java.util.ArrayList; // Added this import for placeholder

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LawsuitViewModel extends ViewModel {

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();
    public LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public LiveData<String> errorMessage = _errorMessage;

    private final MutableLiveData<String> _pdfUrl = new MutableLiveData<>();
    public LiveData<String> pdfUrl = _pdfUrl;

    private final MutableLiveData<Boolean> _isSuccess = new MutableLiveData<>();
    public LiveData<Boolean> isSuccess = _isSuccess;

    // LiveData for Lawsuit History
    private final MutableLiveData<List<com.mercusuar.alvinbasari.lawsuit.data.LawsuitHistoryItem>> _historyList = new MutableLiveData<>();
    public LiveData<List<com.mercusuar.alvinbasari.lawsuit.data.LawsuitHistoryItem>> historyList = _historyList;

    private final MutableLiveData<String> _historyErrorMessage = new MutableLiveData<>();
    public LiveData<String> historyErrorMessage = _historyErrorMessage;

    // LiveData for Lawsuit Limit Check
    private final MutableLiveData<Boolean> _canCreateLawsuit = new MutableLiveData<>();
    public LiveData<Boolean> canCreateLawsuit = _canCreateLawsuit;

    private final MutableLiveData<String> _limitCheckErrorMessage = new MutableLiveData<>();
    public LiveData<String> limitCheckErrorMessage = _limitCheckErrorMessage;


    public void fetchLawsuitHistory(String token) {
        _isLoading.setValue(true);
        _historyErrorMessage.setValue(null);

        RetrofitClient.getLawsuitApiService().getLawsuitHistory(token).enqueue(new Callback<com.mercusuar.alvinbasari.lawsuit.data.HistoryResponse>() {
            @Override
            public void onResponse(Call<com.mercusuar.alvinbasari.lawsuit.data.HistoryResponse> call, Response<com.mercusuar.alvinbasari.lawsuit.data.HistoryResponse> response) {
                _isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    _historyList.setValue(response.body().getHistory());
                } else {
                    _historyErrorMessage.setValue("Gagal memuat riwayat.");
                }
            }

            @Override
            public void onFailure(Call<com.mercusuar.alvinbasari.lawsuit.data.HistoryResponse> call, Throwable t) {
                _isLoading.setValue(false);
                _historyErrorMessage.setValue("Error jaringan: " + t.getMessage());
            }
        });
    }

    public void checkLawsuitLimit(String token) {
        _isLoading.setValue(true);
        _limitCheckErrorMessage.setValue(null);

        RetrofitClient.getLawsuitApiService().getLawsuitStatus(token).enqueue(new Callback<com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse>() {
            @Override
            public void onResponse(Call<com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse> call, Response<com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse> response) {
                _isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse statusResponse = response.body();

                    // Set ability to create based on server response data
                    boolean canCreate = statusResponse.getData() != null && statusResponse.getData().canCreateNew();
                    _canCreateLawsuit.setValue(canCreate);

                    // If the server indicates a business logic failure (like limit reached), use its specific message
                    if (!statusResponse.isSuccess() && statusResponse.getMessage() != null) {
                        _limitCheckErrorMessage.setValue(statusResponse.getMessage());
                    } else if (!canCreate) {
                        // Fallback message if server says cannot create but provides no specific message
                        _limitCheckErrorMessage.setValue("Anda tidak dapat membuat gugatan baru saat ini.");
                    }
                } else {
                    // Handle technical failures (e.g., HTTP 404, 500)
                    _limitCheckErrorMessage.setValue("Gagal memeriksa status limit. Kode: " + response.code());
                    _canCreateLawsuit.setValue(false); // Assume false on failure
                }
            }

            @Override
            public void onFailure(Call<com.mercusuar.alvinbasari.lawsuit.data.LawsuitStatusResponse> call, Throwable t) {
                _isLoading.setValue(false);
                _limitCheckErrorMessage.setValue("Error jaringan saat memeriksa limit: " + t.getMessage());
                _canCreateLawsuit.setValue(false); // Assume false on failure
            }
        });
    }

    public void createLawsuit(LawsuitRequest request) {
        _isLoading.setValue(true);
        _errorMessage.setValue(null); // Clear previous errors
        _pdfUrl.setValue(null);     // Clear previous PDF URL
        _isSuccess.setValue(false); // Reset success status

        RetrofitClient.getLawsuitApiService().createLawsuit(request).enqueue(new Callback<LawsuitResponse>() {
            @Override
            public void onResponse(Call<LawsuitResponse> call, Response<LawsuitResponse> response) {
                _isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    LawsuitResponse lawsuitResponse = response.body();
                    if ("success".equals(lawsuitResponse.getStatus())) {
                        _isSuccess.setValue(true);
                        if (lawsuitResponse.getData() != null) {
                            _pdfUrl.setValue(lawsuitResponse.getData().getPdfUrl());
                        } else {
                            _errorMessage.setValue("Respon sukses, namun data PDF tidak ditemukan.");
                        }
                    } else {
                        // Handle business logic errors contained in a 2xx response
                        _errorMessage.setValue(lawsuitResponse.getMessage());
                    }
                } else {
                    // Handle HTTP errors (4xx, 5xx)
                    String errorMessage = "Terjadi error yang tidak diketahui.";
                    if (response.errorBody() != null) {
                        try {
                            // ✅ FIX: Read errorBody string ONCE and reuse it
                            String errorBodyString = response.errorBody().string();
                            
                            // Try to parse as JSON error response
                            com.google.gson.Gson gson = new com.google.gson.Gson();
                            LawsuitResponse errorResponse = gson.fromJson(errorBodyString, LawsuitResponse.class);
                            
                            if (errorResponse != null && errorResponse.getMessage() != null) {
                                errorMessage = errorResponse.getMessage();
                            } else {
                                // If parsing fails, show raw error body
                                errorMessage = errorBodyString;
                            }
                        } catch (Exception e) {
                            // If exception occurs during parsing, show generic error
                            errorMessage = "Gagal membaca respons error. Kode: " + response.code() + 
                                          ". Error: " + e.getMessage();
                        }
                    } else {
                        errorMessage = "Gagal membuat surat gugatan. Kode: " + response.code();
                    }
                    _errorMessage.setValue(errorMessage);
                }
            }

            @Override
            public void onFailure(Call<LawsuitResponse> call, Throwable t) {
                _isLoading.setValue(false);
                
                // Provide more specific error messages based on exception type
                String errorMsg = "Terjadi kesalahan jaringan";
                
                if (t instanceof java.net.SocketTimeoutException) {
                    errorMsg = "Koneksi timeout. Periksa koneksi internet Anda.";
                } else if (t instanceof java.net.UnknownHostException) {
                    errorMsg = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.";
                } else if (t instanceof java.io.IOException) {
                    errorMsg = "Terjadi kesalahan saat membaca data: " + t.getMessage();
                } else {
                    errorMsg = "Error jaringan: " + t.getMessage();
                }
                
                _errorMessage.setValue(errorMsg);
            }
        });
    }

    public void onResultNavigationComplete() {
        _errorMessage.setValue(null);
        _pdfUrl.setValue(null);
    }

    // Metode untuk mereset status canCreateLawsuit dari luar ViewModel
    public void resetCanCreateLawsuitStatus() {
        _canCreateLawsuit.setValue(null);
    }

    // Metode untuk mereset pesan error limit
    public void resetLimitCheckErrorMessage() {
        _limitCheckErrorMessage.setValue(null);
    }
}
