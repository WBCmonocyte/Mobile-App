package com.easysport.controller;

import com.easysport.dto.ApiResponse;
import com.easysport.dto.TournamentResponse;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.service.AuthService;
import com.easysport.service.BookingRules;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;
    private final AuthService authService;
    private final Clock clock;

    public TournamentController(
            TournamentRepository tournamentRepository,
            TournamentTeamRepository tournamentTeamRepository,
            AuthService authService,
            Clock clock
    ) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.authService = authService;
        this.clock = clock;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<TournamentResponse>>> getUpcomingTournaments(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        User user = authService.authenticate(authHeader);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Tournament> list = tournamentRepository.findUpcomingTournaments(now);

        List<TournamentResponse> response = list.stream().map(t -> {
            String startsAtIso = t.getStartsAt() != null
                    ? t.getStartsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    : null;
            String endsAtIso = t.getEndsAt() != null
                    ? t.getEndsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    : null;
            String courtId = t.getCourt() != null ? t.getCourt().getId() : null;
            String courtName = t.getCourt() != null ? t.getCourt().getName() : null;
            String address = t.getCourt() != null ? t.getCourt().getAddress() : null;
            int registeredCount = (int) tournamentTeamRepository.countByTournamentId(t.getId());
            boolean alreadyRegistered = user != null && !tournamentTeamRepository
                    .findByTournamentIdAndCaptainUserId(t.getId(), user.getId()).isEmpty();

            return new TournamentResponse(
                    t.getId(),
                    t.getTitle(),
                    courtId,
                    courtName,
                    address,
                    startsAtIso,
                    endsAtIso,
                    t.getMaxTeams(),
                    Boolean.TRUE.equals(t.getIsDemo()),
                    registeredCount,
                    t.getEntryFee() != null ? t.getEntryFee() : 0,
                    t.getPrizePool(),
                    t.getDescription(),
                    t.getSportType(),
                    t.getFormatType(),
                    alreadyRegistered
            );
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách giải đấu sắp tới thành công", response));
    }

    @PostMapping("/{id}/register")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerForTournament(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        User user = authService.authenticate(authHeader);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập để đăng ký giải đấu.");
        }
        if (!"USER".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ tài khoản người chơi mới được đăng ký giải đấu.");
        }

        Tournament tournament = tournamentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournament.getStartsAt() == null || !tournament.getStartsAt().isAfter(LocalDateTime.now(clock))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã bắt đầu hoặc đã đóng đăng ký.");
        }

        String teamName = body.get("teamName") == null ? "" : body.get("teamName").toString().trim();
        if (teamName.isEmpty() || teamName.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đội phải có từ 1 đến 120 ký tự.");
        }
        if (!tournamentTeamRepository.findByTournamentIdAndCaptainUserId(id, user.getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản của bạn đã đăng ký giải đấu này.");
        }

        int maxTeams = tournament.getMaxTeams() != null ? tournament.getMaxTeams() : 8;
        long registeredCount = tournamentTeamRepository.countByTournamentId(id);
        if (registeredCount >= maxTeams) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã đủ số lượng đội tham gia.");
        }

        TournamentTeam team = new TournamentTeam(
                "team_" + UUID.randomUUID().toString().substring(0, 8),
                id,
                teamName,
                user.getFullName(),
                user.getPhone(),
                false,
                "Đăng ký trực tuyến"
        );
        team.setCaptainUserId(user.getId());
        tournamentTeamRepository.save(team);

        return ResponseEntity.ok(ApiResponse.success("Đăng ký giải đấu thành công", Map.of(
                "tournamentId", id,
                "teamName", teamName,
                "registeredTeamsCount", registeredCount + 1,
                "maxTeams", maxTeams
        )));
    }
}
