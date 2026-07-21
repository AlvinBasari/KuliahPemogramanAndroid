package com.mercusuar.alvinbasari.lawsuit.data;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class HistoryResponse {
    private boolean success;
    private String message; // Opsional, untuk pesan error atau info
    @SerializedName("data")
    private List<LawsuitHistoryItem> history;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<LawsuitHistoryItem> getHistory() {
        return history;
    }

    public void setHistory(List<LawsuitHistoryItem> history) {
        this.history = history;
    }
}
