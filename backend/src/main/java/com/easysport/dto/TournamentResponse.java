package com.easysport.dto;

public class TournamentResponse {
    private String id;
    private String title;
    private String courtId;
    private String courtName;
    private String address;
    private String startsAt;
    private String endsAt;
    private Integer maxTeams;
    private Boolean isDemo;
    private Integer registeredTeamsCount;
    private Integer entryFee;
    private String prizePool;
    private String description;
    private String sportType;
    private String formatType;
    private Boolean alreadyRegistered;

    public TournamentResponse() {}

    public TournamentResponse(String id, String title, String courtId, String courtName, String address,
                              String startsAt, String endsAt, Integer maxTeams, Boolean isDemo,
                              Integer registeredTeamsCount, Integer entryFee, String prizePool, String description,
                              String sportType, String formatType, Boolean alreadyRegistered) {
        this.id = id;
        this.title = title;
        this.courtId = courtId;
        this.courtName = courtName;
        this.address = address;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.maxTeams = maxTeams;
        this.isDemo = isDemo;
        this.registeredTeamsCount = registeredTeamsCount;
        this.entryFee = entryFee;
        this.prizePool = prizePool;
        this.description = description;
        this.sportType = sportType;
        this.formatType = formatType;
        this.alreadyRegistered = alreadyRegistered;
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

    public String getCourtId() {
        return courtId;
    }

    public void setCourtId(String courtId) {
        this.courtId = courtId;
    }

    public String getCourtName() {
        return courtName;
    }

    public void setCourtName(String courtName) {
        this.courtName = courtName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(String startsAt) {
        this.startsAt = startsAt;
    }

    public String getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(String endsAt) {
        this.endsAt = endsAt;
    }

    public Integer getMaxTeams() {
        return maxTeams;
    }

    public void setMaxTeams(Integer maxTeams) {
        this.maxTeams = maxTeams;
    }

    public Boolean getIsDemo() {
        return isDemo;
    }

    public void setIsDemo(Boolean isDemo) {
        this.isDemo = isDemo;
    }

    public Integer getRegisteredTeamsCount() { return registeredTeamsCount; }
    public void setRegisteredTeamsCount(Integer registeredTeamsCount) { this.registeredTeamsCount = registeredTeamsCount; }

    public Integer getEntryFee() { return entryFee; }
    public void setEntryFee(Integer entryFee) { this.entryFee = entryFee; }

    public String getPrizePool() { return prizePool; }
    public void setPrizePool(String prizePool) { this.prizePool = prizePool; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSportType() { return sportType; }
    public void setSportType(String sportType) { this.sportType = sportType; }

    public String getFormatType() { return formatType; }
    public void setFormatType(String formatType) { this.formatType = formatType; }

    public Boolean getAlreadyRegistered() { return alreadyRegistered; }
    public void setAlreadyRegistered(Boolean alreadyRegistered) { this.alreadyRegistered = alreadyRegistered; }
}
