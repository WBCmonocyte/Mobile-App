package com.easysport.service;

import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentMatchRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class MatchReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(MatchReminderScheduler.class);
    private static final DateTimeFormatter LEGACY_SCHEDULE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM '·' HH:mm");

    private final TournamentMatchRepository matchRepository;
    private final TournamentTeamRepository teamRepository;
    private final TournamentRepository tournamentRepository;
    private final NotificationService notificationService;
    private final Clock clock;

    public MatchReminderScheduler(TournamentMatchRepository matchRepository,
                                  TournamentTeamRepository teamRepository,
                                  TournamentRepository tournamentRepository,
                                  NotificationService notificationService,
                                  Clock clock) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.tournamentRepository = tournamentRepository;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void sendUpcomingMatchReminders() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime windowEnd = now.plusMinutes(60);
        List<TournamentMatch> scheduled = matchRepository.findByStatusIgnoreCase("SCHEDULED");
        Set<String> tournamentIds = new HashSet<>();
        for (TournamentMatch match : scheduled) {
            if (match.getTournamentId() != null) tournamentIds.add(match.getTournamentId());
        }

        Map<String, Tournament> tournaments = new HashMap<>();
        tournamentRepository.findAllById(tournamentIds).forEach(t -> tournaments.put(t.getId(), t));

        for (TournamentMatch match : scheduled) {
            try {
                LocalDateTime startTime = resolveStartTime(match, tournaments.get(match.getTournamentId()));
                if (startTime == null || startTime.isBefore(now) || startTime.isAfter(windowEnd)) continue;

                Set<String> teamIds = new HashSet<>();
                if (match.getHomeTeamId() != null) teamIds.add(match.getHomeTeamId());
                if (match.getAwayTeamId() != null) teamIds.add(match.getAwayTeamId());
                if (teamIds.isEmpty()) continue;

                List<TournamentTeam> teams = teamRepository.findByIdIn(new ArrayList<>(teamIds));
                String timeText = startTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
                String body = String.format("Trận đấu %s vs %s bắt đầu lúc %s.",
                        match.getHomeTeamName() != null ? match.getHomeTeamName() : "Chờ xác định",
                        match.getAwayTeamName() != null ? match.getAwayTeamName() : "Chờ xác định",
                        timeText);

                for (TournamentTeam team : teams) {
                    if (team.getCaptainUserId() == null || team.getCaptainUserId().isBlank()) continue;
                    notificationService.createNotification(
                            team.getCaptainUserId(),
                            "MATCH_REMINDER",
                            "Lịch thi đấu sắp diễn ra!",
                            body,
                            null,
                            "MATCH_REMINDER:" + match.getId() + ":" + team.getCaptainUserId()
                    );
                }
                log.info("Processed match reminder for Match ID: {}", match.getId());
            } catch (Exception e) {
                log.error("Failed to process reminder for Match ID: {}", match.getId(), e);
            }
        }
    }

    private LocalDateTime resolveStartTime(TournamentMatch match, Tournament tournament) {
        if (match.getScheduledAtDateTime() != null) return match.getScheduledAtDateTime();
        if (tournament == null || tournament.getStartsAt() == null
                || match.getScheduledAt() == null || match.getScheduledAt().isBlank()) {
            return null;
        }

        try {
            TemporalAccessor parsed = LEGACY_SCHEDULE_FORMAT.parse(match.getScheduledAt());
            LocalDateTime resolved = LocalDateTime.of(
                    tournament.getStartsAt().getYear(),
                    parsed.get(ChronoField.MONTH_OF_YEAR),
                    parsed.get(ChronoField.DAY_OF_MONTH),
                    parsed.get(ChronoField.HOUR_OF_DAY),
                    parsed.get(ChronoField.MINUTE_OF_HOUR)
            );
            if (resolved.isBefore(tournament.getStartsAt().minusDays(1))) {
                resolved = resolved.plusYears(1);
            }
            return resolved;
        } catch (RuntimeException e) {
            log.warn("Cannot parse legacy schedule for match {}: {}", match.getId(), e.getMessage());
            return null;
        }
    }
}
