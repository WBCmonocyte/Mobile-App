package com.easysport.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tournament_teams")
public class TournamentTeam {

    @Id
    @Column(length = 50)
    private String id;

    @Column(name = "tournament_id", nullable = false, length = 50)
    private String tournamentId;

    @Column(name = "team_name", nullable = false, length = 120)
    private String teamName;

    @Column(name = "captain_name", length = 100)
    private String captainName;

    @Column(name = "captain_phone", length = 40)
    private String captainPhone;

    @Column(name = "captain_user_id", length = 50)
    private String captainUserId;

    @Column(name = "fee_paid", nullable = false)
    private Boolean feePaid = false;

    @Column(name = "checked_in")
    private Boolean checkedIn = false;

    @Column(name = "group_name", length = 20)
    private String groupName;

    @Column(length = 300)
    private String note;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public TournamentTeam() {}

    public TournamentTeam(String id, String tournamentId, String teamName, String captainName, String captainPhone, Boolean feePaid, String note) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.teamName = teamName;
        this.captainName = captainName;
        this.captainPhone = captainPhone;
        this.feePaid = Boolean.TRUE.equals(feePaid);
        this.note = note;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getCaptainName() { return captainName; }
    public void setCaptainName(String captainName) { this.captainName = captainName; }

    public String getCaptainPhone() { return captainPhone; }
    public void setCaptainPhone(String captainPhone) { this.captainPhone = captainPhone; }

    public String getCaptainUserId() { return captainUserId; }
    public void setCaptainUserId(String captainUserId) { this.captainUserId = captainUserId; }

    public Boolean getFeePaid() { return feePaid; }
    public void setFeePaid(Boolean feePaid) { this.feePaid = feePaid; }

    public Boolean getCheckedIn() { return checkedIn; }
    public void setCheckedIn(Boolean checkedIn) { this.checkedIn = checkedIn; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
