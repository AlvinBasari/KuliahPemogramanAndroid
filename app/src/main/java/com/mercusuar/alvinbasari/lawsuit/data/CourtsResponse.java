package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * API response wrapper for courts list endpoint.
 */
public class CourtsResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private List<Court> data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Court> getData() {
        return data;
    }

    public void setData(List<Court> data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return "success".equals(status);
    }
}
