package com.easysport.controller;

import com.easysport.dto.ApiResponse;
import com.easysport.dto.TournamentResponse;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.AuthService;
import com.easysport.service.BookingRules;
import com.easysport.service.TournamentScheduleService;
import com.easysport.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentRepository tournamentRepository;
    private final Clock clock;

    @Autowired(required = false)
    private TournamentTeamRepository tournamentTeamRepository;

    @Autowired(required = false)
    private TournamentScheduleService tournamentScheduleService;

    @Autowired(required = false)
    private AuthService authService;

    @Autowired(required = false)
    private WalletService walletService;

    @Autowired(required = false)
    private com.easysport.service.NotificationService notificationService;

    public TournamentController(TournamentRepository tournamentRepository, Clock clock) {
        this.tournamentRepository = tournamentRepository;
        this.clock = clock;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<TournamentResponse>>> getUpcomingTournaments() {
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

            return new TournamentResponse(
                    t.getId(),
                    t.getTitle(),
                    courtId,
                    courtName,
                    address,
                    startsAtIso,
                    endsAtIso,
                    t.getMaxTeams(),
                    Boolean.TRUE.equals(t.getIsDemo())
            );
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách giải đấu sắp tới thành công", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllPublicTournaments(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        User user = resolveOptionalUser(authHeader);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Tournament> list = tournamentRepository.findAllWithCourtOrderByStartsAtDesc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Tournament t : list) {
            result.add(toPublicTournamentMap(t, now, user));
        }
        return ResponseEntity.ok(ApiResponse.success("Danh sách giải đấu", result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTournamentDetail(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        User user = resolveOptionalUser(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        return ResponseEntity.ok(ApiResponse.success("Chi tiết giải đấu", toPublicTournamentMap(t, LocalDateTime.now(clock), user)));
    }

    @PostMapping("/{id}/register")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerTeam(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        if (authService == null || tournamentTeamRepository == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Hệ thống đăng ký giải đấu chưa sẵn sàng.");
        }
        User user = authService.authenticate(authHeader);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập để đăng ký giải đấu.");
        }
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));

        LocalDateTime now = LocalDateTime.now(clock);
        List<TournamentTeam> existingTeams = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(t.getId());

        // Chặn đăng ký nếu giải đã kết thúc hoặc đã bắt đầu đá
        Map<String, Object> currentState = toPublicTournamentMap(t, now, user);
        String currentStatus = String.valueOf(currentState.getOrDefault("status", "UPCOMING"));
        if ("ENDED".equalsIgnoreCase(currentStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã kết thúc, không thể đăng ký thêm.");
        }
        if ("ONGOING".equalsIgnoreCase(currentStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đang diễn ra, đã đóng cổng đăng ký đội mới.");
        }

        int maxTeams = t.getMaxTeams() != null ? t.getMaxTeams() : 8;
        if (existingTeams.size() >= maxTeams) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã đủ " + maxTeams + " đội đăng ký.");
        }

        String teamName = body.get("teamName") != null ? String.valueOf(body.get("teamName")).trim() : "";
        if (teamName.length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên đội (tối thiểu 2 ký tự).");
        }
        String captainName = body.get("captainName") != null && !String.valueOf(body.get("captainName")).isBlank()
                ? String.valueOf(body.get("captainName")).trim()
                : (user.getFullName() != null ? user.getFullName() : "Đội trưởng");
        String captainPhone = body.get("captainPhone") != null && !String.valueOf(body.get("captainPhone")).isBlank()
                ? String.valueOf(body.get("captainPhone")).trim()
                : (user.getPhone() != null ? user.getPhone() : "");
        String note = body.get("note") != null ? String.valueOf(body.get("note")).trim() : "";
        String paymentMethod = body.get("paymentMethod") != null
                ? String.valueOf(body.get("paymentMethod")).trim().toUpperCase()
                : "COUNTER";

        // Chặn 1 tài khoản đăng ký nhiều lần cho cùng 1 giải
        boolean alreadyByUser = tournamentTeamRepository.existsByTournamentIdAndCaptainUserId(t.getId(), user.getId())
                || existingTeams.stream().anyMatch(tm ->
                        user.getPhone() != null && !user.getPhone().isBlank()
                                && user.getPhone().trim().equalsIgnoreCase(tm.getCaptainPhone() != null ? tm.getCaptainPhone().trim() : ""));
        if (alreadyByUser) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bạn đã đăng ký đội tham gia giải đấu này rồi.");
        }
        boolean duplicateName = existingTeams.stream()
                .anyMatch(tm -> tm.getTeamName() != null && tm.getTeamName().trim().equalsIgnoreCase(teamName));
        if (duplicateName) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tên đội \"" + teamName + "\" đã tồn tại trong giải đấu.");
        }

        int entryFee = t.getEntryFee() != null ? t.getEntryFee() : 0;
        boolean feePaid = entryFee <= 0;
        if (entryFee > 0 && "WALLET".equals(paymentMethod)) {
            if (walletService == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Ví EasySport tạm thời không khả dụng.");
            }
            try {
                walletService.debitWallet(
                        user.getId(),
                        entryFee,
                        "DEBIT_TOURNAMENT",
                        "Lệ phí giải đấu: " + t.getTitle() + " (" + teamName + ")",
                        null,
                        null,
                        "TOURNAMENT_REG:" + t.getId() + ":" + user.getId()
                );
                feePaid = true;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
            }
        }

        TournamentTeam team = new TournamentTeam(
                "team_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12),
                t.getId(),
                teamName,
                captainName,
                captainPhone,
                feePaid,
                note
        );
        team.setCaptainUserId(user.getId());
        tournamentTeamRepository.save(team);

        if (notificationService != null) {
            notificationService.createNotification(
                    user.getId(),
                    "TOURNAMENT_REGISTERED",
                    "Đăng ký giải đấu thành công",
                    "Đội " + teamName + " đã ghi danh giải " + t.getTitle() + (feePaid && entryFee > 0 ? " (Đã thanh toán Ví)." : "."),
                    null,
                    "tour_reg_user_" + t.getId() + "_" + user.getId()
            );
            if (t.getCourt() != null && t.getCourt().getOwnerId() != null && !t.getCourt().getOwnerId().isBlank()) {
                notificationService.createNotification(
                        t.getCourt().getOwnerId(),
                        "TOURNAMENT_TEAM_REGISTERED",
                        "Đội mới đăng ký giải đấu",
                        "Đội " + teamName + " (" + captainName + ") vừa đăng ký giải " + t.getTitle() + ".",
                        null,
                        "tour_reg_owner_" + team.getId()
                );
            }
        }

        String successMsg = feePaid && entryFee > 0
                ? "Đăng ký đội " + teamName + " và thanh toán lệ phí bằng Ví thành công!"
                : "Đăng ký đội " + teamName + " thành công!";
        return ResponseEntity.ok(ApiResponse.success(successMsg, toPublicTournamentMap(t, now, user)));
    }

    private User resolveOptionalUser(String authHeader) {
        if (authService == null || authHeader == null || authHeader.isBlank()) return null;
        try {
            return authService.authenticate(authHeader);
        } catch (Exception ignored) {
            return null;
        }
    }

    private Map<String, Object> toPublicTournamentMap(Tournament t, LocalDateTime now, User user) {
        String startsAtIso = t.getStartsAt() != null
                ? t.getStartsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";
        String endsAtIso = t.getEndsAt() != null
                ? t.getEndsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";
        String status = "UPCOMING";
        if (t.getEndsAt() != null && now.isAfter(t.getEndsAt())) {
            status = "ENDED";
        } else if (t.getStartsAt() != null && !now.isBefore(t.getStartsAt())) {
            status = "ONGOING";
        }

        List<TournamentTeam> teams = tournamentTeamRepository != null
                ? tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(t.getId())
                : Collections.emptyList();

        boolean registeredByMe = false;
        String myTeamName = "";
        boolean myTeamFeePaid = false;
        List<Map<String, Object>> teamMaps = new ArrayList<>();
        for (TournamentTeam tm : teams) {
            Map<String, Object> tmMap = new LinkedHashMap<>();
            tmMap.put("id", tm.getId());
            tmMap.put("tournamentId", tm.getTournamentId());
            tmMap.put("teamName", tm.getTeamName());
            tmMap.put("captainName", tm.getCaptainName() != null ? tm.getCaptainName() : "");
            tmMap.put("captainPhone", tm.getCaptainPhone() != null ? tm.getCaptainPhone() : "");
            tmMap.put("feePaid", Boolean.TRUE.equals(tm.getFeePaid()));
            tmMap.put("checkedIn", Boolean.TRUE.equals(tm.getCheckedIn()));
            tmMap.put("groupName", tm.getGroupName() != null ? tm.getGroupName() : "");
            tmMap.put("note", tm.getNote() != null ? tm.getNote() : "");
            tmMap.put("createdAt", tm.getCreatedAt() != null ? tm.getCreatedAt().toString() : "");
            teamMaps.add(tmMap);

            if (user != null) {
                boolean matchUserId = tm.getCaptainUserId() != null && tm.getCaptainUserId().equals(user.getId());
                boolean matchPhone = user.getPhone() != null && !user.getPhone().isBlank()
                        && tm.getCaptainPhone() != null
                        && user.getPhone().trim().equalsIgnoreCase(tm.getCaptainPhone().trim());
                if (matchUserId || matchPhone) {
                    registeredByMe = true;
                    myTeamName = tm.getTeamName();
                    myTeamFeePaid = Boolean.TRUE.equals(tm.getFeePaid());
                }
            }
        }

        Map<String, Object> schedulePayload = tournamentScheduleService != null
                ? tournamentScheduleService.buildSchedulePayload(t, teams)
                : Map.of("matches", Collections.emptyList(), "standings", Collections.emptyList(), "championName", "");

        String championName = String.valueOf(schedulePayload.getOrDefault("championName", ""));
        Object rawMatchesObj = schedulePayload.get("matches");
        boolean hasFinishedMatch = false;
        if (rawMatchesObj instanceof List<?> matchList) {
            for (Object item : matchList) {
                if (item instanceof Map<?, ?> mm && "FINISHED".equalsIgnoreCase(String.valueOf(mm.get("status")))) {
                    hasFinishedMatch = true;
                    break;
                }
            }
        }
        if (!championName.isBlank()) {
            status = "ENDED";
        } else if (hasFinishedMatch && "UPCOMING".equals(status)) {
            status = "ONGOING";
        }

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("courtId", t.getCourt() != null ? t.getCourt().getId() : "");
        m.put("courtName", t.getCourt() != null ? t.getCourt().getName() : "");
        m.put("address", t.getCourt() != null ? t.getCourt().getAddress() : "");
        m.put("startsAt", startsAtIso);
        m.put("endsAt", endsAtIso);
        m.put("maxTeams", t.getMaxTeams() != null ? t.getMaxTeams() : 8);
        m.put("entryFee", t.getEntryFee() != null ? t.getEntryFee() : 0);
        m.put("prizePool", t.getPrizePool() != null ? t.getPrizePool() : "");
        m.put("contactPhone", t.getContactPhone() != null ? t.getContactPhone() : "");
        m.put("description", t.getDescription() != null ? t.getDescription() : "");
        m.put("sportType", t.getSportType() != null ? t.getSportType() : "Bóng đá");
        m.put("formatType", t.getFormatType() != null ? t.getFormatType() : "KNOCKOUT");
        m.put("status", status);
        m.put("registeredTeams", teams.size());
        m.put("teams", teamMaps);
        m.put("matches", schedulePayload.getOrDefault("matches", Collections.emptyList()));
        m.put("standings", schedulePayload.getOrDefault("standings", Collections.emptyList()));
        m.put("championName", championName);
        m.put("registeredByMe", registeredByMe);
        m.put("myTeamName", myTeamName);
        m.put("myTeamFeePaid", myTeamFeePaid);
        return m;
    }
}
