package com.easysport.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CreateTournamentRequest {
    private String name;
    private String sportType; // FOOTBALL, BADMINTON, PICKLEBALL
    private BigDecimal entryFee;
    private Integer maxTeams;
    private LocalDateTime registrationDeadline;
    private String format; // KNOCKOUT, ROUND_ROBIN
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSportType() { return sportType; }
    public void setSportType(String sportType) { this.sportType = sportType; }

    public BigDecimal getEntryFee() { return entryFee; }
    public void setEntryFee(BigDecimal entryFee) { this.entryFee = entryFee; }

    public Integer getMaxTeams() { return maxTeams; }
    public void setMaxTeams(Integer maxTeams) { this.maxTeams = maxTeams; }

    public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDateTime registrationDeadline) { this.registrationDeadline = registrationDeadline; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}