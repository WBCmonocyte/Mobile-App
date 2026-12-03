package com.easysport;

import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentMatchRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.MatchReminderScheduler;
import com.easysport.service.NotificationService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MatchReminderSchedulerTest {

    @Test
    void sendsOneInAppReminderToEachRegisteredCaptainWithinTheHour() {
        Clock clock = Clock.fixed(
                LocalDateTime.of(2026, 12, 2, 10, 0)
                        .atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(),
                ZoneId.of("Asia/Ho_Chi_Minh"));
        TournamentMatchRepository matches = mock(TournamentMatchRepository.class);
        TournamentTeamRepository teams = mock(TournamentTeamRepository.class);
        TournamentRepository tournaments = mock(TournamentRepository.class);
        NotificationService notifications = mock(NotificationService.class);

        Tournament tournament = new Tournament();
        tournament.setId("tour_1");
        tournament.setStartsAt(LocalDateTime.of(2026, 12, 2, 8, 0));
        TournamentMatch match = new TournamentMatch();
        match.setId("match_1");
        match.setTournamentId("tour_1");
        match.setScheduledAtDateTime(LocalDateTime.of(2026, 12, 2, 10, 30));
        match.setHomeTeamId("team_1");
        match.setHomeTeamName("Home");
        match.setAwayTeamId("team_2");
        match.setAwayTeamName("Away");

        TournamentTeam home = new TournamentTeam();
        home.setId("team_1");
        home.setCaptainUserId("user_1");
        TournamentTeam away = new TournamentTeam();
        away.setId("team_2");
        away.setCaptainUserId("user_2");

        when(matches.findByStatusIgnoreCase("SCHEDULED")).thenReturn(List.of(match));
        when(tournaments.findAllById(anyIterable())).thenReturn(List.of(tournament));
        when(teams.findByIdIn(anyList())).thenReturn(List.of(home, away));

        MatchReminderScheduler scheduler = new MatchReminderScheduler(
                matches, teams, tournaments, notifications, clock);
        scheduler.sendUpcomingMatchReminders();

        verify(notifications).createNotification(
                eq("user_1"), eq("MATCH_REMINDER"), anyString(), contains("10:30"),
                isNull(), eq("MATCH_REMINDER:match_1:user_1"));
        verify(notifications).createNotification(
                eq("user_2"), eq("MATCH_REMINDER"), anyString(), contains("10:30"),
                isNull(), eq("MATCH_REMINDER:match_1:user_2"));
        verifyNoMoreInteractions(notifications);
    }
}
