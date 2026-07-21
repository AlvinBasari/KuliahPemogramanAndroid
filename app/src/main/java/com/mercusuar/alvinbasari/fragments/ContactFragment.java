package com.mercusuar.alvinbasari.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mercusuar.alvinbasari.LoginActivity;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.network.ApiResponse;
import com.mercusuar.alvinbasari.network.ContactRequest;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.network.Topic;
import com.mercusuar.alvinbasari.network.TopicResponse;
import com.mercusuar.alvinbasari.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContactFragment extends Fragment {

    private Spinner spinnerTopic;
    private Spinner spinnerUrgency;
    private EditText etPhone;
    private EditText etMessage;
    private Button btnSend;
    private SessionManager sessionManager;
    private List<Topic> topicList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact, container, false);

        sessionManager = new SessionManager(requireContext());

        spinnerTopic = view.findViewById(R.id.spinner_topic);
        spinnerUrgency = view.findViewById(R.id.spinner_urgency);
        etPhone = view.findViewById(R.id.et_phone);
        etMessage = view.findViewById(R.id.et_message);
        btnSend = view.findViewById(R.id.btn_send);

        setupUrgencySpinner();
        loadTopics();

        btnSend.setOnClickListener(v -> sendMessage());

        return view;
    }

    private void setupUrgencySpinner() {
        String[] urgencyLevels = {"important", "medium", "not_important"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, urgencyLevels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUrgency.setAdapter(adapter);
    }

    private void loadTopics() {
        RetrofitClient.getContactApiService().getTopics().enqueue(new Callback<TopicResponse>() {
            @Override
            public void onResponse(Call<TopicResponse> call, Response<TopicResponse> response) {
                if (!isAdded()) return;
                
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    topicList = response.body().getData();
                    ArrayAdapter<Topic> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, topicList);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTopic.setAdapter(adapter);
                } else {
                    Toast.makeText(requireContext(), "Gagal memuat topik", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TopicResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        Topic selectedTopic = (Topic) spinnerTopic.getSelectedItem();
        String urgency = (String) spinnerUrgency.getSelectedItem();
        String phone = etPhone.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (selectedTopic == null) {
            Toast.makeText(requireContext(), "Pilih topik terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }


        String selectedTopicName = selectedTopic.getName(); // For logging if needed

        // Phone is optional, send null if empty
        if (phone.isEmpty()) {
            phone = null;
        }

        // Validate other required fields
        if (message.isEmpty()) {
            Toast.makeText(requireContext(), "Pesan harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        ContactRequest request = new ContactRequest(selectedTopic.getId(), message, phone, urgency);
        String token = "Bearer " + sessionManager.getAuthToken();

        RetrofitClient.getContactApiService().sendMessage(token, request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        // Clear inputs
                        etPhone.setText("");
                        etMessage.setText("");
                        if (spinnerTopic.getAdapter() != null && spinnerTopic.getAdapter().getCount() > 0) {
                             spinnerTopic.setSelection(0);
                        }
                        if (spinnerUrgency.getAdapter() != null && spinnerUrgency.getAdapter().getCount() > 0) {
                             spinnerUrgency.setSelection(0);
                        }
                    } else {
                        Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(requireContext(), "Sesi berkahir, silakan login kembali", Toast.LENGTH_SHORT).show();
                    logout();
                } else {
                     Toast.makeText(requireContext(), "Gagal mengirim pesan: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        sessionManager.clearSession();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
