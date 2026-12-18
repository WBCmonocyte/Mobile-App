package com.easysport.controller;

import com.easysport.dto.ApiResponse;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.AuthService;
import com.easysport.service.BookingRules;
import com.easysport.service.TournamentScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ Giải đấu dành cho Nhân viên trực quầy (STAFF):
 * - Xem danh sách giải đấu sắp / đang / đã diễn ra
 * - Ghi danh đội tham gia tại quầy
 * - Xác nhận thu lệ phí đội
 * - Check-in điểm danh đội đến thi đấu
 * (Không cho phép tạo, sửa hoặc xóa giải đấu / xóa đội).
 */
@RestController
@RequestMapping("/api/staff/tournaments")
public class StaffTournamentController {

    private static final DateTimeFormatter LOCAL_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final AuthService authService;
    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;
    private final Clock clock;

    @Autowired(required = false)
    private TournamentScheduleService tournamentScheduleService;

    public StaffTournamentController(
            AuthService authService,
            TournamentRepository tournamentRepository,
            TournamentTeamRepository tournamentTeamRepository,
            Clock clock
    ) {
        this.authService = authService;
        this.tournamentRepository = tournamentRepository;
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.clock = clock;
    }

    private User requireStaffOrOwner(String authHeader) {
        User user = authService.authenticate(authHeader);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn.");
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "USER";
        if (!role.equals("STAFF") && !role.equals("OWNER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không có quyền Nhân viên.");
        }
        return user;
    }

    private Map<String, Object> toTournamentMap(Tournament t, LocalDateTime now) {
        String status;
        if (t.getEndsAt() != null && now.isAfter(t.getEndsAt())) {
            status = "ENDED";
        } else if (t.getStartsAt() != null && !now.isBefore(t.getStartsAt())) {
            status = "ONGOING";
        } else {
            status = "UPCOMING";
        }

        String startsAtIso = t.getStartsAt() != null
                ? t.getStartsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";
        String endsAtIso = t.getEndsAt() != null
                ? t.getEndsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";

        List<TournamentTeam> teams = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(t.getId());
        int paidCount = (int) teams.stream().filter(tm -> Boolean.TRUE.equals(tm.getFeePaid())).count();
        int entryFeeVal = t.getEntryFee() != null ? t.getEntryFee() : 0;
        long collectedFee = (long) paidCount * entryFeeVal;
        List<Map<String, Object>> teamsJson = teams.stream().map(tm -> {
            Map<String, Object> tmMap = new LinkedHashMap<>();
            tmMap.put("id", tm.getId());
            tmMap.put("teamName", tm.getTeamName());
            tmMap.put("captainName", tm.getCaptainName() != null ? tm.getCaptainName() : "");
            tmMap.put("captainPhone", tm.getCaptainPhone() != null ? tm.getCaptainPhone() : "");
            tmMap.put("feePaid", Boolean.TRUE.equals(tm.getFeePaid()));
            tmMap.put("checkedIn", Boolean.TRUE.equals(tm.getCheckedIn()));
            tmMap.put("groupName", tm.getGroupName() != null ? tm.getGroupName() : "");
            tmMap.put("note", tm.getNote() != null ? tm.getNote() : "");
            return tmMap;
        }).collect(Collectors.toList());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("courtId", t.getCourt() != null ? t.getCourt().getId() : "");
        m.put("courtName", t.getCourt() != null ? t.getCourt().getName() : "");
        m.put("address", t.getCourt() != null ? t.getCourt().getAddress() : "");
        m.put("startsAt", startsAtIso);
        m.put("endsAt", endsAtIso);
        m.put("startsAtLocal", t.getStartsAt() != null ? t.getStartsAt().format(LOCAL_FMT) : "");
        m.put("endsAtLocal", t.getEndsAt() != null ? t.getEndsAt().format(LOCAL_FMT) : "");
        m.put("maxTeams", t.getMaxTeams() != null ? t.getMaxTeams() : 8);
        m.put("entryFee", entryFeeVal);
        m.put("prizePool", t.getPrizePool() != null ? t.getPrizePool() : "");
        m.put("contactPhone", t.getContactPhone() != null ? t.getContactPhone() : "");
        m.put("description", t.getDescription() != null ? t.getDescription() : "");
        m.put("sportType", t.getSportType() != null && !t.getSportType().isBlank() ? t.getSportType() : "FOOTBALL");
        m.put("formatType", t.getFormatType() != null && !t.getFormatType().isBlank() ? t.getFormatType() : "KNOCKOUT");
        m.put("registeredTeamsCount", teams.size());
        m.put("paidTeamsCount", paidCount);
        m.put("collectedFee", collectedFee);
        m.put("teams", teamsJson);
        if (tournamentScheduleService != null) {
            Map<String, Object> sched = tournamentScheduleService.buildSchedulePayload(t, teams);
            m.putAll(sched);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> matchList = (List<Map<String, Object>>) sched.getOrDefault("matches", Collections.emptyList());
            String champ = String.valueOf(sched.getOrDefault("championName", ""));
            if (!champ.isBlank()) {
                status = "ENDED";
            } else if (!matchList.isEmpty()) {
                boolean anyFinished = matchList.stream().anyMatch(mm -> "FINISHED".equalsIgnoreCase(String.valueOf(mm.get("status"))));
                if (anyFinished && "UPCOMING".equals(status)) {
                    status = "ONGOING";
                }
            }
        } else {
            m.put("matches", Collections.emptyList());
            m.put("standings", Collections.emptyList());
            m.put("championName", "");
            m.put("runnerUpName", "");
        }
        m.put("status", status);
        m.put("isDemo", Boolean.TRUE.equals(t.getIsDemo()));
        return m;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getStaffTournaments(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        requireStaffOrOwner(authHeader);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Map<String, Object>> result = tournamentRepository.findAllWithCourtOrderByStartsAtDesc()
                .stream()
                .map(t -> toTournamentMap(t, now))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Tải danh sách giải đấu thành công", result));
    }

    @PostMapping("/{id}/teams")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerTeamAtCounter(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        requireStaffOrOwner(authHeader);
        Tournament t = tournamentRepository.lockForRegistration(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        String teamName = body.get("teamName") != null ? body.get("teamName").toString().trim() : "";
        if (teamName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên đội.");
        }
        List<TournamentTeam> existing = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(id);
        int maxTeams = t.getMaxTeams() != null ? t.getMaxTeams() : 8;
        if (existing.stream().anyMatch(team -> teamName.equalsIgnoreCase(
                team.getTeamName() == null ? "" : team.getTeamName().trim()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tên đội đã tồn tại trong giải đấu.");
        }
        if (existing.size() >= maxTeams) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã đủ " + maxTeams + " đội tối đa.");
        }
        TournamentTeam team = new TournamentTeam(
                "team_" + UUID.randomUUID().toString().substring(0, 8),
                id,
                teamName,
                body.get("captainName") != null ? body.get("captainName").toString().trim() : "",
                body.get("captainPhone") != null ? body.get("captainPhone").toString().trim() : "",
                Boolean.TRUE.equals(body.get("feePaid")),
                body.get("note") != null ? body.get("note").toString().trim() : ""
        );
        tournamentTeamRepository.save(team);
        return ResponseEntity.ok(ApiResponse.success("Đã ghi danh đội tại quầy", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PatchMapping("/{id}/teams/{teamId}/toggle-fee")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleTeamFeeAtCounter(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String teamId
    ) {
        requireStaffOrOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        TournamentTeam team = tournamentTeamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đội."));
        team.setFeePaid(!Boolean.TRUE.equals(team.getFeePaid()));
        tournamentTeamRepository.save(team);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật lệ phí đội", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PatchMapping("/{id}/teams/{teamId}/toggle-checkin")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleTeamCheckIn(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String teamId
    ) {
        requireStaffOrOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        TournamentTeam team = tournamentTeamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đội."));
        team.setCheckedIn(!Boolean.TRUE.equals(team.getCheckedIn()));
        tournamentTeamRepository.save(team);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật điểm danh đội", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PatchMapping("/{id}/matches/{matchId}/score")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateMatchScoreAtCounter(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String matchId,
            @RequestBody Map<String, Object> body
    ) {
        requireStaffOrOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournamentScheduleService == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chức năng lịch thi đấu chưa sẵn sàng.");
        }
        int homeScore = body.get("homeScore") instanceof Number n ? n.intValue() : 0;
        int awayScore = body.get("awayScore") instanceof Number n ? n.intValue() : 0;
        tournamentScheduleService.updateMatchScore(id, matchId, homeScore, awayScore);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật tỉ số trận đấu", toTournamentMap(t, LocalDateTime.now(clock))));
    }
}
