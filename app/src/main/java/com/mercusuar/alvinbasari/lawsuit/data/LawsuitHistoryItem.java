package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;

public class LawsuitHistoryItem {
    private String id;
    private String title;
    private String status;
    private String created_at;
    @SerializedName("pdf_url")
    private String pdf_file;
    
    @SerializedName("admin_notes")
    private String admin_notes;

    // Dibutuhkan constructor kosong untuk beberapa library deserialization
    public LawsuitHistoryItem() {}

    public LawsuitHistoryItem(String id, String title, String status, String createdAt, String pdfFile) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.created_at = createdAt;
        this.pdf_file = pdfFile;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return created_at;
    }

    public void setCreatedAt(String createdAt) {
        this.created_at = createdAt;
    }

    public String getPdfFile() {
        return pdf_file;
    }

    public void setPdfFile(String pdfFile) {
        this.pdf_file = pdfFile;
    }

    public String getAdminNotes() {
        return admin_notes;
    }

    public void setAdminNotes(String adminNotes) {
        this.admin_notes = adminNotes;
    }
}
