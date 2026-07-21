package com.mercusuar.alvinbasari.recipe;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

/**
 * Response dari my_submissions API
 * {
 *   "status": "success",
 *   "submissions": [
 *     {
 *       "id": 1,
 *       "name": "Nasi Goreng",
 *       "category": "Indonesian",
 *       "status": "pending",
 *       "admin_notes": null,
 *       "created_at": "2024-01-01 12:00:00",
 *       "updated_at": "2024-01-01 12:00:00"
 *     }
 *   ]
 * }
 */
public class MySubmissionsResponse {
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("submissions")
    private List<Submission> submissions;

    public String getStatus() {
        return status;
    }

    public List<Submission> getSubmissions() {
        return submissions != null ? submissions : new ArrayList<>();
    }

    public boolean isSuccess() {
        return "success".equalsIgnoreCase(status);
    }

    /**
     * Model untuk satu pengajuan resep
     */
    public static class Submission {
        @SerializedName("id")
        private int id;

        @SerializedName("name")
        private String name;

        @SerializedName("category")
        private String category;

        @SerializedName("status")
        private String status; // pending, approved, rejected

        @SerializedName("admin_notes")
        private String adminNotes;

        @SerializedName("created_at")
        private String createdAt;

        @SerializedName("updated_at")
        private String updatedAt;

        // Getters
        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public String getStatus() {
            return status;
        }

        public String getAdminNotes() {
            return adminNotes;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        /**
         * Mengembalikan warna berdasarkan status
         */
        public int getStatusColor() {
            switch (status != null ? status.toLowerCase() : "") {
                case "approved":
                    return android.graphics.Color.parseColor("#4CAF50"); // Green
                case "rejected":
                    return android.graphics.Color.parseColor("#F44336"); // Red
                case "pending":
                default:
                    return android.graphics.Color.parseColor("#FF9800"); // Orange
            }
        }

        /**
         * Mengembalikan label status dalam bahasa Indonesia
         */
        public String getStatusLabel() {
            switch (status != null ? status.toLowerCase() : "") {
                case "approved":
                    return "Disetujui";
                case "rejected":
                    return "Ditolak";
                case "pending":
                default:
                    return "Menunggu Review";
            }
        }
    }
}
