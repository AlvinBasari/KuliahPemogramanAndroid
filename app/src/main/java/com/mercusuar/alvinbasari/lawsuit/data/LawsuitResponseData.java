package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;

public class LawsuitResponseData {
    @SerializedName("request_id")
    private int requestId;

    @SerializedName("pdf_url")
    private String pdfUrl;

    @SerializedName("pdf_path")
    private String pdfPath;

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }
}
