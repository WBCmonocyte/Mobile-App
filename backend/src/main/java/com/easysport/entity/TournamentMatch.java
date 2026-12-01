package com.easysport.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tournament_matches")
public class TournamentMatch {

    @Id
    @Column(length = 50)
    private String id;

    @Column(name = "tournament_id", nullable = false, length = 50)
    private String tournamentId;

    @Column(nullable = false, length = 30)
    private String stage; // GROUP, QUARTER, SEMI, THIRD_PLACE, FINAL

    @Column(name = "group_name", length = 20)
    private String groupName; // A, B, C, D or null for knockout

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber = 1;

    @Column(name = "match_order", nullable = false)
    private Integer matchOrder = 1;

    @Column(name = "home_team_id", length = 50)
    private String homeTeamId;

    @Column(name = "home_team_name", length = 120)
    private String homeTeamName;

    @Column(name = "away_team_id", length = 50)
    private String awayTeamId;

    @Column(name = "away_team_name", length = 120)
    private String awayTeamName;

    @Column(name = "home_score")
    private Integer homeScore;

    @Column(name = "away_score")
    private Integer awayScore;

    @Column(nullable = false, length = 20)
    private String status = "SCHEDULED"; // SCHEDULED, FINISHED

    @Column(name = "scheduled_at", length = 40)
    private String scheduledAt; // VD: "05/12 · 08:00"

    @Column(name = "next_match_id", length = 50)
    private String nextMatchId;

    @Column(name = "next_slot", length = 10)
    private String nextSlot; // HOME or AWAY

    @Column(name = "loser_next_match_id", length = 50)
    private String loserNextMatchId;

    @Column(name = "loser_next_slot", length = 10)
    private String loserNextSlot; // HOME or AWAY

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public TournamentMatch() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Integer getRoundNumber() { return roundNumber; }
    public void setRoundNumber(Integer roundNumber) { this.roundNumber = roundNumber; }

    public Integer getMatchOrder() { return matchOrder; }
    public void setMatchOrder(Integer matchOrder) { this.matchOrder = matchOrder; }

    public String getHomeTeamId() { return homeTeamId; }
    public void setHomeTeamId(String homeTeamId) { this.homeTeamId = homeTeamId; }

    public String getHomeTeamName() { return homeTeamName; }
    public void setHomeTeamName(String homeTeamName) { this.homeTeamName = homeTeamName; }

    public String getAwayTeamId() { return awayTeamId; }
    public void setAwayTeamId(String awayTeamId) { this.awayTeamId = awayTeamId; }

    public String getAwayTeamName() { return awayTeamName; }
    public void setAwayTeamName(String awayTeamName) { this.awayTeamName = awayTeamName; }

    public Integer getHomeScore() { return homeScore; }
    public void setHomeScore(Integer homeScore) { this.homeScore = homeScore; }

    public Integer getAwayScore() { return awayScore; }
    public void setAwayScore(Integer awayScore) { this.awayScore = awayScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }

    public String getNextMatchId() { return nextMatchId; }
    public void setNextMatchId(String nextMatchId) { this.nextMatchId = nextMatchId; }

    public String getNextSlot() { return nextSlot; }
    public void setNextSlot(String nextSlot) { this.nextSlot = nextSlot; }

    public String getLoserNextMatchId() { return loserNextMatchId; }
    public void setLoserNextMatchId(String loserNextMatchId) { this.loserNextMatchId = loserNextMatchId; }

    public String getLoserNextSlot() { return loserNextSlot; }
    public void setLoserNextSlot(String loserNextSlot) { this.loserNextSlot = loserNextSlot; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
