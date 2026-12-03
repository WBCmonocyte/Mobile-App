package com.easysport.dto;

public class RegisterTeamRequest {
    private String teamName;
    private String contactPhone;
    private boolean useWallet;

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public boolean isUseWallet() { return useWallet; }
    public void setUseWallet(boolean useWallet) { this.useWallet = useWallet; }
}