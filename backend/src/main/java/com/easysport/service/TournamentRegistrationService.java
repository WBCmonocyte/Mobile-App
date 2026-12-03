package com.easysport.service;

import com.easysport.dto.RegisterTeamRequest;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentTeam;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TournamentRegistrationService {

    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;
    private final WalletService walletService;
    private final Clock clock;

    public TournamentRegistrationService(TournamentRepository tournamentRepository,
                                         TournamentTeamRepository tournamentTeamRepository,
                                         WalletService walletService,
                                         Clock clock) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.walletService = walletService;
        this.clock = clock;
    }

    @Transactional
    public TournamentTeam registerTeam(String userId, String userName, String userPhone,
                                       String tournamentId, RegisterTeamRequest request) {
        if (request == null || request.getTeamName() == null || request.getTeamName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên đội hoặc VĐV.");
        }

        Tournament tournament = tournamentRepository.findByIdForUpdate(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Giải đấu không tồn tại."));
        if (tournament.getStartsAt() == null || !LocalDateTime.now(clock).isBefore(tournament.getStartsAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã bắt đầu hoặc ngừng nhận đăng ký.");
        }
        if (tournament.getMaxTeams() == null || tournament.getMaxTeams() < 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu chưa cấu hình số đội tối đa hợp lệ.");
        }
        if (tournamentTeamRepository.existsByTournamentIdAndCaptainUserId(tournamentId, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản này đã đăng ký giải đấu.");
        }
        if (tournamentTeamRepository.countByTournamentId(tournamentId) >= tournament.getMaxTeams()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã đủ số lượng đội đăng ký.");
        }

        String teamId = "team_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        int entryFee = tournament.getEntryFee() != null ? tournament.getEntryFee() : 0;
        if (entryFee > 0) {
            if (!request.isUseWallet()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giải đấu thu phí hiện chỉ hỗ trợ thanh toán qua Ví EasySport.");
            }
            walletService.debitWallet(
                    userId,
                    entryFee,
                    "DEBIT_TOURNAMENT",
                    "Phí đăng ký giải đấu: " + tournament.getTitle(),
                    null,
                    null,
                    "TOURNAMENT_REGISTRATION:" + tournamentId + ":" + userId
            );
        }

        TournamentTeam team = new TournamentTeam();
        team.setId(teamId);
        team.setTournamentId(tournamentId);
        team.setTeamName(request.getTeamName().trim());
        team.setCaptainName(userName);
        team.setCaptainPhone(request.getContactPhone() != null && !request.getContactPhone().isBlank()
                ? request.getContactPhone().trim() : userPhone);
        team.setCaptainUserId(userId);
        team.setFeePaid(entryFee == 0 || request.isUseWallet());
        return tournamentTeamRepository.save(team);
    }
}