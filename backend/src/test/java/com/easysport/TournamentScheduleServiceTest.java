package com.easysport;

import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentMatchRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.TournamentScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TournamentScheduleServiceTest {
    private final TournamentTeamRepository teams = mock(TournamentTeamRepository.class);
    private final TournamentMatchRepository matches = mock(TournamentMatchRepository.class);
    private final TournamentScheduleService service = new TournamentScheduleService(teams, matches);

    private TournamentMatch semifinal() {
        TournamentMatch match = new TournamentMatch();
        match.setId("semi");
        match.setTournamentId("cup");
        match.setStage("SEMI");
        match.setHomeTeamId("A");
        match.setAwayTeamId("B");
        when(matches.findById("semi")).thenReturn(Optional.of(match));
        return match;
    }

    @Test
    void finishedMatchPreventsRedraw() {
        Tournament cup = new Tournament();
        cup.setId("cup");
        cup.setFormatType("KNOCKOUT");
        when(teams.findByTournamentIdOrderByCreatedAtAsc("cup"))
                .thenReturn(List.of(new TournamentTeam(), new TournamentTeam()));
        TournamentMatch played = semifinal();
        played.setStatus("FINISHED");
        when(matches.findByTournamentIdOrderByMatchOrderAsc("cup")).thenReturn(List.of(played));

        assertThrows(ResponseStatusException.class, () -> service.generateSchedule(cup));
        verify(matches, never()).deleteByTournamentId(anyString());
    }

    @Test
    void onlyGroupMatchesCanEndInDraw() {
        TournamentMatch match = semifinal();
        assertThrows(ResponseStatusException.class, () -> service.updateMatchScore("cup", "semi", 1, 1));
        verify(matches, never()).save(any());
        match.setStage("GROUP");
        service.updateMatchScore("cup", "semi", 1, 1);
        assertEquals("FINISHED", match.getStatus());
        verify(matches).save(match);
    }

    @Test
    void semifinalRoutesWinnerAndLoserToDifferentMatches() {
        TournamentMatch semi = semifinal();
        semi.setNextMatchId("final");
        semi.setNextSlot("HOME");
        semi.setLoserNextMatchId("third");
        semi.setLoserNextSlot("AWAY");
        TournamentMatch championship = new TournamentMatch();
        TournamentMatch third = new TournamentMatch();
        when(matches.findById("final")).thenReturn(Optional.of(championship));
        when(matches.findById("third")).thenReturn(Optional.of(third));

        service.updateMatchScore("cup", "semi", 1, 2);
        assertEquals("B", championship.getHomeTeamId());
        assertEquals("A", third.getAwayTeamId());
        verify(matches).save(championship);
        verify(matches).save(third);
    }
}
