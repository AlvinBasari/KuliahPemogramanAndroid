package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;

public class LawsuitStatusResponse {
    private boolean success;
    private String message; // Opsional, untuk pesan error atau info
    @SerializedName("data")
    private LawsuitStatusData data;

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

    public LawsuitStatusData getData() {
        return data;
    }

    public void setData(LawsuitStatusData data) {
        this.data = data;
    }

    public static class LawsuitStatusData {
        @SerializedName("lawsuit_count")
        private int lawsuitCount;
        @SerializedName("lawsuit_limit")
        private int lawsuitLimit;
        @SerializedName("can_create_new")
        private boolean canCreateNew;

        public int getLawsuitCount() {
            return lawsuitCount;
        }

        public void setLawsuitCount(int lawsuitCount) {
            this.lawsuitCount = lawsuitCount;
        }

        public int getLawsuitLimit() {
            return lawsuitLimit;
        }

        public void setLawsuitLimit(int lawsuitLimit) {
            this.lawsuitLimit = lawsuitLimit;
        }

        public boolean canCreateNew() {
            return canCreateNew;
        }

        public void setCanCreateNew(boolean canCreateNew) {
            this.canCreateNew = canCreateNew;
        }
    }
}
