package com.easysport.service;

import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentMatchRepository;
import com.easysport.repository.TournamentTeamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TournamentScheduleService {

    private static final DateTimeFormatter MATCH_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM · HH:mm");

    private final TournamentTeamRepository teamRepository;
    private final TournamentMatchRepository matchRepository;

    public TournamentScheduleService(
            TournamentTeamRepository teamRepository,
            TournamentMatchRepository matchRepository
    ) {
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional
    public void generateSchedule(Tournament tournament) {
        List<TournamentTeam> teams = new ArrayList<>(
                teamRepository.findByTournamentIdOrderByCreatedAtAsc(tournament.getId())
        );
        String format = tournament.getFormatType() != null
                ? tournament.getFormatType().trim().toUpperCase()
                : "KNOCKOUT";

        if (teams.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cần ít nhất 2 đội đăng ký để tạo lịch thi đấu.");
        }
        if ("GROUP_KNOCKOUT".equals(format) && teams.size() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thể thức Vòng bảng + Knockout cần ít nhất 4 đội.");
        }

        // Chặn bốc thăm lại nếu giải đã có trận có kết quả
        List<TournamentMatch> existing = matchRepository.findByTournamentIdOrderByMatchOrderAsc(tournament.getId());
        boolean anyExistingFinished = existing.stream().anyMatch(m -> "FINISHED".equalsIgnoreCase(m.getStatus()));
        if (anyExistingFinished) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Giải đấu đã có trận có kết quả, không thể bốc thăm lại."
            );
        }

        // Xóa lịch cũ nếu bốc thăm lại (khi chưa đá trận nào)
        matchRepository.deleteByTournamentId(tournament.getId());
        matchRepository.flush();

        // Xáo trộn ngẫu nhiên cho công bằng
        Collections.shuffle(teams);

        List<TournamentMatch> created = new ArrayList<>();
        int[] orderCounter = {1};

        if ("ROUND_ROBIN".equals(format)) {
            for (TournamentTeam tm : teams) {
                tm.setGroupName("A");
            }
            teamRepository.saveAll(teams);
            created.addAll(generateRoundRobinMatches(tournament.getId(), "A", teams, orderCounter));
        } else if ("GROUP_KNOCKOUT".equals(format)) {
            int numGroups = teams.size() >= 12 ? 4 : (teams.size() >= 6 ? 2 : 1);
            String[] groupLabels = {"A", "B", "C", "D"};
            Map<String, List<TournamentTeam>> grouped = new LinkedHashMap<>();
            for (int g = 0; g < numGroups; g++) {
                grouped.put(groupLabels[g], new ArrayList<>());
            }
            for (int i = 0; i < teams.size(); i++) {
                String gName = groupLabels[i % numGroups];
                teams.get(i).setGroupName(gName);
                grouped.get(gName).add(teams.get(i));
            }
            teamRepository.saveAll(teams);

            for (Map.Entry<String, List<TournamentTeam>> entry : grouped.entrySet()) {
                created.addAll(generateRoundRobinMatches(tournament.getId(), entry.getKey(), entry.getValue(), orderCounter));
            }
        } else {
            // KNOCKOUT
            for (TournamentTeam tm : teams) {
                tm.setGroupName(null);
            }
            teamRepository.saveAll(teams);
            created.addAll(buildKnockoutBracket(tournament.getId(), teams, orderCounter));
        }

        assignMatchTimes(tournament, created, false);
        matchRepository.saveAll(created);
    }

    @Transactional
    public void advanceToKnockout(Tournament tournament) {
        String format = tournament.getFormatType() != null
                ? tournament.getFormatType().trim().toUpperCase()
                : "KNOCKOUT";
        if (!"GROUP_KNOCKOUT".equals(format)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ áp dụng cho thể thức Vòng bảng + Knockout.");
        }

        List<TournamentTeam> teams = teamRepository.findByTournamentIdOrderByCreatedAtAsc(tournament.getId());
        List<TournamentMatch> allMatches = matchRepository.findByTournamentIdOrderByMatchOrderAsc(tournament.getId());
        List<TournamentMatch> groupMatches = allMatches.stream()
                .filter(m -> "GROUP".equalsIgnoreCase(m.getStage()))
                .collect(Collectors.toList());

        if (groupMatches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng bốc thăm & tạo lịch vòng bảng trước.");
        }
        boolean anyFinished = groupMatches.stream().anyMatch(m -> "FINISHED".equalsIgnoreCase(m.getStatus()));
        if (!anyFinished) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cần cập nhật kết quả vòng bảng trước khi chốt vòng loại trực tiếp.");
        }

        // Chặn tạo lại Playoffs nếu đã có trận Playoffs có kết quả
        List<TournamentMatch> oldKnockout = allMatches.stream()
                .filter(m -> !"GROUP".equalsIgnoreCase(m.getStage()))
                .collect(Collectors.toList());
        boolean anyKnockoutFinished = oldKnockout.stream().anyMatch(m -> "FINISHED".equalsIgnoreCase(m.getStatus()));
        if (anyKnockoutFinished) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vòng Playoffs đã có trận có kết quả, không thể tạo lại nhánh đấu."
            );
        }
        if (!oldKnockout.isEmpty()) {
            matchRepository.deleteAll(oldKnockout);
            matchRepository.flush();
        }

        Map<String, List<StandingCalc>> standingsByGroup = computeStandingsByGroup(teams, groupMatches);
        List<String> groups = new ArrayList<>(standingsByGroup.keySet());
        Collections.sort(groups);

        Map<String, TournamentTeam> teamById = teams.stream()
                .collect(Collectors.toMap(TournamentTeam::getId, tm -> tm, (a, b) -> a));

        List<TournamentTeam> seeded = new ArrayList<>();
        if (groups.size() == 1) {
            List<StandingCalc> gA = standingsByGroup.get(groups.get(0));
            if (gA.size() >= 4) {
                // #1 vs #4, #2 vs #3
                seeded.add(teamById.get(gA.get(0).teamId));
                seeded.add(teamById.get(gA.get(3).teamId));
                seeded.add(teamById.get(gA.get(1).teamId));
                seeded.add(teamById.get(gA.get(2).teamId));
            } else if (gA.size() >= 2) {
                seeded.add(teamById.get(gA.get(0).teamId));
                seeded.add(teamById.get(gA.get(1).teamId));
            }
        } else if (groups.size() == 2) {
            List<StandingCalc> gA = standingsByGroup.get(groups.get(0));
            List<StandingCalc> gB = standingsByGroup.get(groups.get(1));
            if (gA.size() >= 2 && gB.size() >= 2) {
                // Nhất A vs Nhì B, Nhất B vs Nhì A
                seeded.add(teamById.get(gA.get(0).teamId));
                seeded.add(teamById.get(gB.get(1).teamId));
                seeded.add(teamById.get(gB.get(0).teamId));
                seeded.add(teamById.get(gA.get(1).teamId));
            }
        } else if (groups.size() >= 4) {
            List<StandingCalc> gA = standingsByGroup.get(groups.get(0));
            List<StandingCalc> gB = standingsByGroup.get(groups.get(1));
            List<StandingCalc> gC = standingsByGroup.get(groups.get(2));
            List<StandingCalc> gD = standingsByGroup.get(groups.get(3));
            if (gA.size() >= 2 && gB.size() >= 2 && gC.size() >= 2 && gD.size() >= 2) {
                // Tứ kết: A1-B2, C1-D2, B1-A2, D1-C2
                seeded.add(teamById.get(gA.get(0).teamId));
                seeded.add(teamById.get(gB.get(1).teamId));
                seeded.add(teamById.get(gC.get(0).teamId));
                seeded.add(teamById.get(gD.get(1).teamId));
                seeded.add(teamById.get(gB.get(0).teamId));
                seeded.add(teamById.get(gA.get(1).teamId));
                seeded.add(teamById.get(gD.get(0).teamId));
                seeded.add(teamById.get(gC.get(1).teamId));
            }
        }

        seeded.removeIf(Objects::isNull);
        if (seeded.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đủ đội hợp lệ để tạo vòng loại trực tiếp.");
        }

        int nextOrder = groupMatches.stream().mapToInt(TournamentMatch::getMatchOrder).max().orElse(0) + 1;
        int[] orderCounter = {nextOrder};
        List<TournamentMatch> knockoutMatches = buildKnockoutBracket(tournament.getId(), seeded, orderCounter);
        assignMatchTimes(tournament, knockoutMatches, true);
        matchRepository.saveAll(knockoutMatches);
    }

    @Transactional
    public void updateMatchScore(String tournamentId, String matchId, int homeScore, int awayScore) {
        if (homeScore < 0 || awayScore < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tỉ số phải lớn hơn hoặc bằng 0.");
        }
        TournamentMatch match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy trận đấu."));
        if (!Objects.equals(tournamentId, match.getTournamentId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trận đấu không thuộc giải này.");
        }
        if (match.getHomeTeamId() == null || match.getAwayTeamId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trận đấu chưa đủ 2 đội để nhập tỉ số.");
        }
        boolean isKnockout = !"GROUP".equalsIgnoreCase(match.getStage());
        if (isKnockout && homeScore == awayScore) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trận loại trực tiếp cần phân thắng bại (nhập tỉ số sau luân lưu nếu hòa)."
            );
        }

        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setStatus("FINISHED");
        matchRepository.save(match);

        if (isKnockout) {
            boolean homeWon = homeScore > awayScore;
            String winnerId = homeWon ? match.getHomeTeamId() : match.getAwayTeamId();
            String winnerName = homeWon ? match.getHomeTeamName() : match.getAwayTeamName();
            String loserId = homeWon ? match.getAwayTeamId() : match.getHomeTeamId();
            String loserName = homeWon ? match.getAwayTeamName() : match.getHomeTeamName();

            if (match.getNextMatchId() != null) {
                matchRepository.findById(match.getNextMatchId()).ifPresent(next -> {
                    if ("HOME".equalsIgnoreCase(match.getNextSlot())) {
                        next.setHomeTeamId(winnerId);
                        next.setHomeTeamName(winnerName);
                    } else {
                        next.setAwayTeamId(winnerId);
                        next.setAwayTeamName(winnerName);
                    }
                    matchRepository.save(next);
                });
            }
            if (match.getLoserNextMatchId() != null) {
                matchRepository.findById(match.getLoserNextMatchId()).ifPresent(third -> {
                    if ("HOME".equalsIgnoreCase(match.getLoserNextSlot())) {
                        third.setHomeTeamId(loserId);
                        third.setHomeTeamName(loserName);
                    } else {
                        third.setAwayTeamId(loserId);
                        third.setAwayTeamName(loserName);
                    }
                    matchRepository.save(third);
                });
            }
        }
    }

    public Map<String, Object> buildSchedulePayload(Tournament t, List<TournamentTeam> teams) {
        List<TournamentMatch> matches = matchRepository.findByTournamentIdOrderByMatchOrderAsc(t.getId());
        List<Map<String, Object>> matchesJson = matches.stream().map(m -> {
            Map<String, Object> mm = new LinkedHashMap<>();
            mm.put("id", m.getId());
            mm.put("stage", m.getStage());
            mm.put("groupName", m.getGroupName() != null ? m.getGroupName() : "");
            mm.put("roundNumber", m.getRoundNumber() != null ? m.getRoundNumber() : 1);
            mm.put("matchOrder", m.getMatchOrder() != null ? m.getMatchOrder() : 1);
            mm.put("homeTeamId", m.getHomeTeamId() != null ? m.getHomeTeamId() : "");
            mm.put("homeTeamName", m.getHomeTeamName() != null ? m.getHomeTeamName() : "Chờ xác định");
            mm.put("awayTeamId", m.getAwayTeamId() != null ? m.getAwayTeamId() : "");
            mm.put("awayTeamName", m.getAwayTeamName() != null ? m.getAwayTeamName() : "Chờ xác định");
            mm.put("homeScore", m.getHomeScore());
            mm.put("awayScore", m.getAwayScore());
            mm.put("status", m.getStatus() != null ? m.getStatus() : "SCHEDULED");
            mm.put("scheduledAt", m.getScheduledAt() != null ? m.getScheduledAt() : "");
            return mm;
        }).collect(Collectors.toList());

        List<TournamentMatch> groupMatches = matches.stream()
                .filter(m -> "GROUP".equalsIgnoreCase(m.getStage()))
                .collect(Collectors.toList());

        Map<String, List<StandingCalc>> byGroup = computeStandingsByGroup(teams, groupMatches);
        List<Map<String, Object>> standingsJson = new ArrayList<>();
        List<String> sortedGroups = new ArrayList<>(byGroup.keySet());
        Collections.sort(sortedGroups);
        for (String g : sortedGroups) {
            List<StandingCalc> rows = byGroup.get(g);
            for (int i = 0; i < rows.size(); i++) {
                StandingCalc r = rows.get(i);
                Map<String, Object> sm = new LinkedHashMap<>();
                sm.put("groupName", g);
                sm.put("rank", i + 1);
                sm.put("teamId", r.teamId);
                sm.put("teamName", r.teamName);
                sm.put("played", r.played);
                sm.put("won", r.won);
                sm.put("drawn", r.drawn);
                sm.put("lost", r.lost);
                sm.put("goalsFor", r.goalsFor);
                sm.put("goalsAgainst", r.goalsAgainst);
                sm.put("goalDiff", r.goalsFor - r.goalsAgainst);
                sm.put("points", r.points);
                standingsJson.add(sm);
            }
        }

        String championName = "";
        String runnerUpName = "";
        Optional<TournamentMatch> finalMatch = matches.stream()
                .filter(m -> "FINAL".equalsIgnoreCase(m.getStage()) && "FINISHED".equalsIgnoreCase(m.getStatus()))
                .findFirst();
        if (finalMatch.isPresent() && finalMatch.get().getHomeScore() != null && finalMatch.get().getAwayScore() != null) {
            TournamentMatch fm = finalMatch.get();
            if (fm.getHomeScore() >= fm.getAwayScore()) {
                championName = fm.getHomeTeamName();
                runnerUpName = fm.getAwayTeamName();
            } else {
                championName = fm.getAwayTeamName();
                runnerUpName = fm.getHomeTeamName();
            }
        } else if ("ROUND_ROBIN".equalsIgnoreCase(t.getFormatType())
                && !groupMatches.isEmpty()
                && groupMatches.stream().allMatch(m -> "FINISHED".equalsIgnoreCase(m.getStatus()))
                && standingsJson.size() >= 2) {
            championName = String.valueOf(standingsJson.get(0).get("teamName"));
            runnerUpName = String.valueOf(standingsJson.get(1).get("teamName"));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("matches", matchesJson);
        out.put("standings", standingsJson);
        out.put("championName", championName);
        out.put("runnerUpName", runnerUpName);
        return out;
    }

    // ==================== Private Scheduling Helpers ====================

    private void assignMatchTimes(Tournament tournament, List<TournamentMatch> matches, boolean isPlayoffPhase) {
        LocalDateTime start = tournament.getStartsAt() != null
                ? tournament.getStartsAt()
                : LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);
        LocalDateTime end = tournament.getEndsAt() != null
                ? tournament.getEndsAt()
                : start.plusHours(9);

        // Nếu là vòng Playoffs của giải nhiều ngày -> đá ngày cuối (hoặc buổi chiều ngày tổ chức)
        LocalDateTime baseTime;
        if (isPlayoffPhase) {
            if (end.toLocalDate().isAfter(start.toLocalDate())) {
                baseTime = end.toLocalDate().atTime(14, 0);
            } else {
                baseTime = start.plusHours(4);
            }
        } else {
            baseTime = start;
        }

        // Xếp mỗi lượt trận cách nhau 60 phút (2 trận đá song song 2 sân con cùng khung giờ)
        for (int i = 0; i < matches.size(); i++) {
            TournamentMatch m = matches.get(i);
            LocalDateTime slotTime;
            if ("FINAL".equalsIgnoreCase(m.getStage())) {
                slotTime = baseTime.plusHours(Math.max(2, (matches.size() / 2)));
            } else if ("THIRD_PLACE".equalsIgnoreCase(m.getStage())) {
                slotTime = baseTime.plusHours(Math.max(1, (matches.size() / 2) - 1));
            } else {
                int slotIndex = i / 2;
                slotTime = baseTime.plusHours(slotIndex);
            }
            if (slotTime.getHour() >= 22) {
                slotTime = slotTime.toLocalDate().plusDays(1).atTime(8 + (i % 4), 0);
            }
            m.setScheduledAt(slotTime.format(MATCH_TIME_FMT));
        }
    }

    private List<TournamentMatch> generateRoundRobinMatches(
            String tournamentId,
            String groupName,
            List<TournamentTeam> groupTeams,
            int[] orderCounter
    ) {
        List<TournamentMatch> list = new ArrayList<>();
        List<TournamentTeam> rotation = new ArrayList<>(groupTeams);
        if (rotation.size() % 2 != 0) {
            rotation.add(null); // bye
        }
        int n = rotation.size();
        int numRounds = n - 1;
        int half = n / 2;

        for (int round = 0; round < numRounds; round++) {
            for (int i = 0; i < half; i++) {
                TournamentTeam home = rotation.get(i);
                TournamentTeam away = rotation.get(n - 1 - i);
                if (home != null && away != null) {
                    TournamentMatch m = new TournamentMatch();
                    m.setId("match_" + UUID.randomUUID().toString().substring(0, 8));
                    m.setTournamentId(tournamentId);
                    m.setStage("GROUP");
                    m.setGroupName(groupName);
                    m.setRoundNumber(round + 1);
                    m.setMatchOrder(orderCounter[0]++);
                    m.setHomeTeamId(home.getId());
                    m.setHomeTeamName(home.getTeamName());
                    m.setAwayTeamId(away.getId());
                    m.setAwayTeamName(away.getTeamName());
                    m.setStatus("SCHEDULED");
                    list.add(m);
                }
            }
            // Rotate all except index 0
            TournamentTeam last = rotation.remove(n - 1);
            rotation.add(1, last);
        }
        return list;
    }

    private List<TournamentMatch> buildKnockoutBracket(
            String tournamentId,
            List<TournamentTeam> seeded,
            int[] orderCounter
    ) {
        List<TournamentMatch> result = new ArrayList<>();
        int count = seeded.size();

        if (count <= 2) {
            TournamentMatch fin = newKnockoutMatch(tournamentId, "FINAL", 1, orderCounter[0]++);
            if (count >= 1) {
                fin.setHomeTeamId(seeded.get(0).getId());
                fin.setHomeTeamName(seeded.get(0).getTeamName());
            }
            if (count >= 2) {
                fin.setAwayTeamId(seeded.get(1).getId());
                fin.setAwayTeamName(seeded.get(1).getTeamName());
            }
            result.add(fin);
            return result;
        }

        if (count <= 4) {
            // 2 Bán kết -> Tranh hạng 3 & Chung kết
            TournamentMatch sf1 = newKnockoutMatch(tournamentId, "SEMI", 1, orderCounter[0]++);
            TournamentMatch sf2 = newKnockoutMatch(tournamentId, "SEMI", 1, orderCounter[0]++);
            TournamentMatch third = newKnockoutMatch(tournamentId, "THIRD_PLACE", 2, orderCounter[0]++);
            TournamentMatch fin = newKnockoutMatch(tournamentId, "FINAL", 2, orderCounter[0]++);

            sf1.setHomeTeamId(seeded.get(0).getId());
            sf1.setHomeTeamName(seeded.get(0).getTeamName());
            sf1.setAwayTeamId(seeded.get(1).getId());
            sf1.setAwayTeamName(seeded.get(1).getTeamName());
            sf1.setNextMatchId(fin.getId());
            sf1.setNextSlot("HOME");
            sf1.setLoserNextMatchId(third.getId());
            sf1.setLoserNextSlot("HOME");

            sf2.setHomeTeamId(seeded.get(2).getId());
            sf2.setHomeTeamName(seeded.get(2).getTeamName());
            if (count >= 4) {
                sf2.setAwayTeamId(seeded.get(3).getId());
                sf2.setAwayTeamName(seeded.get(3).getTeamName());
            } else {
                // Bye cho đội thứ 3 vào thẳng chung kết
                fin.setAwayTeamId(seeded.get(2).getId());
                fin.setAwayTeamName(seeded.get(2).getTeamName());
                sf2.setAwayTeamName("Miễn đấu (Bye)");
                sf2.setHomeScore(1);
                sf2.setAwayScore(0);
                sf2.setStatus("FINISHED");
            }
            sf2.setNextMatchId(fin.getId());
            sf2.setNextSlot("AWAY");
            sf2.setLoserNextMatchId(third.getId());
            sf2.setLoserNextSlot("AWAY");

            result.add(sf1);
            result.add(sf2);
            result.add(third);
            result.add(fin);
            return result;
        }

        // 5..8+ đội: 4 Tứ kết -> 2 Bán kết -> Tranh hạng 3 & Chung kết (lấy tối đa 8 đội đầu cho nhánh chuẩn)
        List<TournamentTeam> top8 = seeded.subList(0, Math.min(8, seeded.size()));
        TournamentMatch qf1 = newKnockoutMatch(tournamentId, "QUARTER", 1, orderCounter[0]++);
        TournamentMatch qf2 = newKnockoutMatch(tournamentId, "QUARTER", 1, orderCounter[0]++);
        TournamentMatch qf3 = newKnockoutMatch(tournamentId, "QUARTER", 1, orderCounter[0]++);
        TournamentMatch qf4 = newKnockoutMatch(tournamentId, "QUARTER", 1, orderCounter[0]++);
        TournamentMatch sf1 = newKnockoutMatch(tournamentId, "SEMI", 2, orderCounter[0]++);
        TournamentMatch sf2 = newKnockoutMatch(tournamentId, "SEMI", 2, orderCounter[0]++);
        TournamentMatch third = newKnockoutMatch(tournamentId, "THIRD_PLACE", 3, orderCounter[0]++);
        TournamentMatch fin = newKnockoutMatch(tournamentId, "FINAL", 3, orderCounter[0]++);

        TournamentMatch[] qfs = {qf1, qf2, qf3, qf4};
        TournamentMatch[] sfTargets = {sf1, sf1, sf2, sf2};
        String[] sfSlots = {"HOME", "AWAY", "HOME", "AWAY"};

        for (int i = 0; i < 4; i++) {
            TournamentMatch qf = qfs[i];
            qf.setNextMatchId(sfTargets[i].getId());
            qf.setNextSlot(sfSlots[i]);
            int homeIdx = i * 2;
            int awayIdx = i * 2 + 1;
            if (homeIdx < top8.size()) {
                qf.setHomeTeamId(top8.get(homeIdx).getId());
                qf.setHomeTeamName(top8.get(homeIdx).getTeamName());
            }
            if (awayIdx < top8.size()) {
                qf.setAwayTeamId(top8.get(awayIdx).getId());
                qf.setAwayTeamName(top8.get(awayIdx).getTeamName());
            } else if (homeIdx < top8.size()) {
                // Bye vào Bán kết
                qf.setAwayTeamName("Miễn đấu (Bye)");
                qf.setHomeScore(1);
                qf.setAwayScore(0);
                qf.setStatus("FINISHED");
                if ("HOME".equals(sfSlots[i])) {
                    sfTargets[i].setHomeTeamId(top8.get(homeIdx).getId());
                    sfTargets[i].setHomeTeamName(top8.get(homeIdx).getTeamName());
                } else {
                    sfTargets[i].setAwayTeamId(top8.get(homeIdx).getId());
                    sfTargets[i].setAwayTeamName(top8.get(homeIdx).getTeamName());
                }
            }
        }

        sf1.setNextMatchId(fin.getId());
        sf1.setNextSlot("HOME");
        sf1.setLoserNextMatchId(third.getId());
        sf1.setLoserNextSlot("HOME");

        sf2.setNextMatchId(fin.getId());
        sf2.setNextSlot("AWAY");
        sf2.setLoserNextMatchId(third.getId());
        sf2.setLoserNextSlot("AWAY");

        result.addAll(Arrays.asList(qf1, qf2, qf3, qf4, sf1, sf2, third, fin));
        return result;
    }

    private TournamentMatch newKnockoutMatch(String tournamentId, String stage, int roundNumber, int order) {
        TournamentMatch m = new TournamentMatch();
        m.setId("match_" + UUID.randomUUID().toString().substring(0, 8));
        m.setTournamentId(tournamentId);
        m.setStage(stage);
        m.setGroupName(null);
        m.setRoundNumber(roundNumber);
        m.setMatchOrder(order);
        m.setStatus("SCHEDULED");
        return m;
    }

    private Map<String, List<StandingCalc>> computeStandingsByGroup(
            List<TournamentTeam> teams,
            List<TournamentMatch> groupMatches
    ) {
        Map<String, StandingCalc> calcMap = new LinkedHashMap<>();
        for (TournamentTeam tm : teams) {
            if (tm.getGroupName() != null && !tm.getGroupName().isBlank()) {
                calcMap.put(tm.getId(), new StandingCalc(tm.getId(), tm.getTeamName(), tm.getGroupName()));
            }
        }
        for (TournamentMatch m : groupMatches) {
            if (!"FINISHED".equalsIgnoreCase(m.getStatus())) continue;
            if (m.getHomeScore() == null || m.getAwayScore() == null) continue;
            StandingCalc h = calcMap.get(m.getHomeTeamId());
            StandingCalc a = calcMap.get(m.getAwayTeamId());
            if (h == null || a == null) continue;
            int hs = m.getHomeScore();
            int as = m.getAwayScore();
            h.played++;
            a.played++;
            h.goalsFor += hs;
            h.goalsAgainst += as;
            a.goalsFor += as;
            a.goalsAgainst += hs;
            if (hs > as) {
                h.won++;
                h.points += 3;
                a.lost++;
            } else if (hs < as) {
                a.won++;
                a.points += 3;
                h.lost++;
            } else {
                h.drawn++;
                a.drawn++;
                h.points += 1;
                a.points += 1;
            }
        }

        Map<String, List<StandingCalc>> grouped = new LinkedHashMap<>();
        for (StandingCalc sc : calcMap.values()) {
            grouped.computeIfAbsent(sc.groupName, k -> new ArrayList<>()).add(sc);
        }
        for (List<StandingCalc> rows : grouped.values()) {
            rows.sort(Comparator
                    .comparingInt((StandingCalc r) -> -r.points)
                    .thenComparingInt(r -> -(r.goalsFor - r.goalsAgainst))
                    .thenComparingInt(r -> -r.goalsFor)
                    .thenComparing(r -> r.teamName));
        }
        return grouped;
    }

    private static class StandingCalc {
        final String teamId;
        final String teamName;
        final String groupName;
        int played = 0;
        int won = 0;
        int drawn = 0;
        int lost = 0;
        int goalsFor = 0;
        int goalsAgainst = 0;
        int points = 0;

        StandingCalc(String teamId, String teamName, String groupName) {
            this.teamId = teamId;
            this.teamName = teamName;
            this.groupName = groupName;
        }
    }
}
