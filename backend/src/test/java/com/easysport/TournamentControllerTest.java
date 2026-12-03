package com.easysport;

import com.easysport.controller.TournamentController;
import com.easysport.dto.ApiResponse;
import com.easysport.dto.TournamentResponse;
import com.easysport.entity.Court;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TournamentControllerTest {

    private TournamentRepository tournamentRepository;
    private TournamentTeamRepository tournamentTeamRepository;
    private AuthService authService;
    private Clock clock;
    private TournamentController tournamentController;

    @BeforeEach
    void setUp() {
        tournamentRepository = mock(TournamentRepository.class);
        tournamentTeamRepository = mock(TournamentTeamRepository.class);
        authService = mock(AuthService.class);
        // Fixed instant: 2026-11-24T10:00:00Z
        Instant instant = Instant.parse("2026-11-24T10:00:00Z");
        clock = Clock.fixed(instant, ZoneId.of("Asia/Ho_Chi_Minh"));
        tournamentController = new TournamentController(tournamentRepository, tournamentTeamRepository, authService, clock);
    }

    @Test
    @DisplayName("Có giải đấu sắp tới: Trả về danh sách giải kèm thông tin sân và múi giờ +07:00")
    void testGetUpcomingTournaments_hasTournaments() {
        Court court = new Court();
        court.setId("hanoi_fb_hoang_cau");
        court.setName("Sân bóng Hoàng Cầu");
        court.setAddress("Số 69 Hoàng Cầu, Đống Đa, Hà Nội");

        Tournament t = new Tournament(
                "demo_hc_dec26",
                court,
                "Cúp bóng đá 7 người Hoàng Cầu",
                LocalDateTime.of(2026, 12, 5, 8, 0),
                LocalDateTime.of(2026, 12, 5, 17, 0),
                8,
                true
        );

        when(tournamentRepository.findUpcomingTournaments(any(LocalDateTime.class)))
                .thenReturn(List.of(t));
        when(tournamentTeamRepository.countByTournamentId(t.getId())).thenReturn(3L);
        when(tournamentTeamRepository.findByTournamentIdAndCaptainUserId(t.getId(), "user-1"))
                .thenReturn(List.of(new TournamentTeam()));
        when(authService.authenticate("Bearer token")).thenReturn(new User("user-1", "user@example.com", "hash", "Player", "0900000000", "", null, "USER", false));

        ResponseEntity<ApiResponse<List<TournamentResponse>>> response = tournamentController.getUpcomingTournaments("Bearer token");

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());

        List<TournamentResponse> list = response.getBody().getData();
        assertEquals(1, list.size());

        TournamentResponse item = list.get(0);
        assertEquals("demo_hc_dec26", item.getId());
        assertEquals("Cúp bóng đá 7 người Hoàng Cầu", item.getTitle());
        assertEquals("hanoi_fb_hoang_cau", item.getCourtId());
        assertEquals("Sân bóng Hoàng Cầu", item.getCourtName());
        assertEquals("Số 69 Hoàng Cầu, Đống Đa, Hà Nội", item.getAddress());
        assertEquals(8, item.getMaxTeams());
        assertTrue(item.getIsDemo());
        assertEquals(3, item.getRegisteredTeamsCount());
        assertTrue(item.getAlreadyRegistered());

        // Kiểm tra múi giờ +07:00 trong chuỗi ISO
        assertTrue(item.getStartsAt().contains("2026-12-05T08:00:00+07:00"));
        assertTrue(item.getEndsAt().contains("2026-12-05T17:00:00+07:00"));
    }

    @Test
    @DisplayName("Không còn giải đấu sắp tới: Trả về danh sách rỗng thành công")
    void testGetUpcomingTournaments_noTournaments() {
        when(tournamentRepository.findUpcomingTournaments(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        ResponseEntity<ApiResponse<List<TournamentResponse>>> response = tournamentController.getUpcomingTournaments(null);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertTrue(response.getBody().getData().isEmpty());
    }

    @Test
    @DisplayName("Đăng ký đội gắn với tài khoản hiện tại và không thu phí tự động")
    void testRegisterForTournament() {
        Court court = new Court();
        court.setId("court-1");
        Tournament tournament = new Tournament(
                "tour-1", court, "Giải cuối tuần",
                LocalDateTime.now(clock).plusDays(5),
                LocalDateTime.now(clock).plusDays(5).plusHours(8),
                8, false
        );
        User user = new User("user-1", "player@example.com", "hash", "Người chơi", "0900000000", "", null, "USER", false);
        when(authService.authenticate("Bearer token")).thenReturn(user);
        when(tournamentRepository.findByIdForUpdate("tour-1")).thenReturn(Optional.of(tournament));
        when(tournamentTeamRepository.findByTournamentIdAndCaptainUserId("tour-1", "user-1")).thenReturn(Collections.emptyList());
        when(tournamentTeamRepository.countByTournamentId("tour-1")).thenReturn(2L);

        tournamentController.registerForTournament("Bearer token", "tour-1", Map.of("teamName", "Đội xanh"));

        org.mockito.ArgumentCaptor<TournamentTeam> teamCaptor = org.mockito.ArgumentCaptor.forClass(TournamentTeam.class);
        verify(tournamentTeamRepository).save(teamCaptor.capture());
        assertEquals("user-1", teamCaptor.getValue().getCaptainUserId());
        assertEquals("Người chơi", teamCaptor.getValue().getCaptainName());
        assertEquals("0900000000", teamCaptor.getValue().getCaptainPhone());
        assertFalse(teamCaptor.getValue().getFeePaid());
    }

    @Test
    @DisplayName("Không cho đăng ký khi giải đấu đã hết chỗ")
    void testRegisterForTournament_full() {
        Court court = new Court();
        Tournament tournament = new Tournament(
                "tour-1", court, "Giải cuối tuần",
                LocalDateTime.now(clock).plusDays(5),
                LocalDateTime.now(clock).plusDays(5).plusHours(8),
                2, false
        );
        when(authService.authenticate("Bearer token"))
                .thenReturn(new User("user-1", "player@example.com", "hash", "Người chơi", "0900000000", "", null, "USER", false));
        when(tournamentRepository.findByIdForUpdate("tour-1")).thenReturn(Optional.of(tournament));
        when(tournamentTeamRepository.findByTournamentIdAndCaptainUserId("tour-1", "user-1")).thenReturn(Collections.emptyList());
        when(tournamentTeamRepository.countByTournamentId("tour-1")).thenReturn(2L);

        assertThrows(ResponseStatusException.class, () ->
                tournamentController.registerForTournament("Bearer token", "tour-1", Map.of("teamName", "Đội mới")));
        verify(tournamentTeamRepository, never()).save(any(TournamentTeam.class));
    }
}
