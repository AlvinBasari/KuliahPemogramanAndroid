package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;

public class LawsuitResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private LawsuitResponseData data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LawsuitResponseData getData() {
        return data;
    }

    public void setData(LawsuitResponseData data) {
        this.data = data;
    }
}
