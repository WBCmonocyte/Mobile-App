package com.easysport.repository;

import com.easysport.entity.TournamentMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentMatchRepository extends JpaRepository<TournamentMatch, String> {
    List<TournamentMatch> findByTournamentIdOrderByMatchOrderAsc(String tournamentId);
    void deleteByTournamentId(String tournamentId);
}
