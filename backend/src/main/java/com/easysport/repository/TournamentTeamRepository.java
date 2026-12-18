package com.easysport.repository;

import com.easysport.entity.TournamentTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentTeamRepository extends JpaRepository<TournamentTeam, String> {
    List<TournamentTeam> findByTournamentIdOrderByCreatedAtAsc(String tournamentId);
    boolean existsByTournamentIdAndCaptainUserId(String tournamentId, String captainUserId);
    void deleteByTournamentId(String tournamentId);
}
