package com.mercusuar.alvinbasari.lawsuit.data;

import com.google.gson.annotations.SerializedName;

public class LawsuitRequest {
    @SerializedName("plaintiff_name")
    private String plaintiffName;

    @SerializedName("plaintiff_occupation")
    private String plaintiffOccupation;

    @SerializedName("plaintiff_address")
    private String plaintiffAddress;

    @SerializedName("defendant_name")
    private String defendantName;

    @SerializedName("defendant_occupation")
    private String defendantOccupation;

    @SerializedName("defendant_address")
    private String defendantAddress;

    @SerializedName("deceased_name")
    private String deceasedName;

    @SerializedName("court_id")
    private Integer courtId;

    @SerializedName("with_provision")
    private boolean withProvision;

    @SerializedName("posita")
    private String posita;

    @SerializedName("petitum_primary")
    private String petitumPrimary;

    @SerializedName("petitum_subsidiary_type")
    private String petitumSubsidiaryType;

    @SerializedName("petitum_subsidiary_detail")
    private String petitumSubsidiaryDetail;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("case_type")
    private String caseType;

    public LawsuitRequest(String plaintiffName, String plaintiffOccupation, String plaintiffAddress, String defendantName, String defendantOccupation, String defendantAddress, String deceasedName, Integer courtId, boolean withProvision, String posita, String petitumPrimary, String petitumSubsidiaryType, String petitumSubsidiaryDetail, Integer userId, String caseType) {
        this.plaintiffName = plaintiffName;
        this.plaintiffOccupation = plaintiffOccupation;
        this.plaintiffAddress = plaintiffAddress;
        this.defendantName = defendantName;
        this.defendantOccupation = defendantOccupation;
        this.defendantAddress = defendantAddress;
        this.deceasedName = deceasedName;
        this.courtId = courtId;
        this.withProvision = withProvision;
        this.posita = posita;
        this.petitumPrimary = petitumPrimary;
        this.petitumSubsidiaryType = petitumSubsidiaryType;
        this.petitumSubsidiaryDetail = petitumSubsidiaryDetail;
        this.userId = userId;
        this.caseType = caseType;
    }

    // Getters and Setters
    public String getPlaintiffName() { return plaintiffName; }
    public void setPlaintiffName(String plaintiffName) { this.plaintiffName = plaintiffName; }

    public String getPlaintiffOccupation() { return plaintiffOccupation; }
    public void setPlaintiffOccupation(String plaintiffOccupation) { this.plaintiffOccupation = plaintiffOccupation; }

    public String getPlaintiffAddress() { return plaintiffAddress; }
    public void setPlaintiffAddress(String plaintiffAddress) { this.plaintiffAddress = plaintiffAddress; }

    public String getDefendantName() { return defendantName; }
    public void setDefendantName(String defendantName) { this.defendantName = defendantName; }

    public String getDefendantOccupation() { return defendantOccupation; }
    public void setDefendantOccupation(String defendantOccupation) { this.defendantOccupation = defendantOccupation; }

    public String getDefendantAddress() { return defendantAddress; }
    public void setDefendantAddress(String defendantAddress) { this.defendantAddress = defendantAddress; }
    
    public String getDeceasedName() { return deceasedName; }
    public void setDeceasedName(String deceasedName) { this.deceasedName = deceasedName; }

    public Integer getCourtId() { return courtId; }
    public void setCourtId(Integer courtId) { this.courtId = courtId; }

    public boolean isWithProvision() { return withProvision; }
    public void setWithProvision(boolean withProvision) { this.withProvision = withProvision; }

    public String getPosita() { return posita; }
    public void setPosita(String posita) { this.posita = posita; }

    public String getPetitumPrimary() { return petitumPrimary; }
    public void setPetitumPrimary(String petitumPrimary) { this.petitumPrimary = petitumPrimary; }

    public String getPetitumSubsidiaryType() { return petitumSubsidiaryType; }
    public void setPetitumSubsidiaryType(String petitumSubsidiaryType) { this.petitumSubsidiaryType = petitumSubsidiaryType; }

    public String getPetitumSubsidiaryDetail() { return petitumSubsidiaryDetail; }
    public void setPetitumSubsidiaryDetail(String petitumSubsidiaryDetail) { this.petitumSubsidiaryDetail = petitumSubsidiaryDetail; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }
}
