package com.easysport;

import com.easysport.dto.RegisterTeamRequest;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.TournamentRegistrationService;
import com.easysport.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TournamentRegistrationServiceTest {

    private TournamentRepository tournamentRepository;
    private TournamentTeamRepository teamRepository;
    private WalletService walletService;
    private TournamentRegistrationService service;
    private Tournament tournament;

    @BeforeEach
    void setUp() {
        tournamentRepository = mock(TournamentRepository.class);
        teamRepository = mock(TournamentTeamRepository.class);
        walletService = mock(WalletService.class);
        service = new TournamentRegistrationService(
                tournamentRepository, teamRepository, walletService,
                Clock.system(ZoneId.of("Asia/Ho_Chi_Minh")));

        tournament = new Tournament();
        tournament.setId("tour_1");
        tournament.setTitle("Cup");
        tournament.setStartsAt(LocalDateTime.now().plusDays(2));
        tournament.setMaxTeams(8);
        tournament.setEntryFee(100_000);

        when(tournamentRepository.findByIdForUpdate("tour_1")).thenReturn(Optional.of(tournament));
        when(teamRepository.existsByTournamentIdAndCaptainUserId("tour_1", "user_1")).thenReturn(false);
        when(teamRepository.countByTournamentId("tour_1")).thenReturn(0L);
        when(teamRepository.save(any(TournamentTeam.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registerTeamDebitsWalletAndPersistsAuthenticatedCaptain() {
        RegisterTeamRequest request = new RegisterTeamRequest();
        request.setTeamName(" Tigers ");
        request.setUseWallet(true);
        request.setContactPhone("0900000000");

        TournamentTeam result = service.registerTeam("user_1", "Player", "0911111111", "tour_1", request);

        assertEquals("Tigers", result.getTeamName());
        assertEquals("user_1", result.getCaptainUserId());
        assertEquals("Player", result.getCaptainName());
        assertEquals("0900000000", result.getCaptainPhone());
        assertTrue(result.getFeePaid());
        verify(walletService).debitWallet(
                "user_1", 100_000, "DEBIT_TOURNAMENT", "Phí đăng ký giải đấu: Cup",
                null, null, "TOURNAMENT_REGISTRATION:tour_1:user_1");
    }

    @Test
    void registerTeamRejectsDuplicateAndDoesNotChargeWallet() {
        when(teamRepository.existsByTournamentIdAndCaptainUserId("tour_1", "user_1")).thenReturn(true);
        RegisterTeamRequest request = new RegisterTeamRequest();
        request.setTeamName("Tigers");
        request.setUseWallet(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.registerTeam("user_1", "Player", "0911111111", "tour_1", request));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(walletService, never()).debitWallet(anyString(), anyInt(), anyString(), anyString(),
                any(), any(), anyString());
        verify(teamRepository, never()).save(any());
    }
}
