package com.easysport.repository;

import com.easysport.entity.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, String> {

    // All registration channels must serialize the capacity check on the same tournament.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tournament t WHERE t.id = :id")
    Optional<Tournament> lockForRegistration(@Param("id") String id);

    @Query("SELECT t FROM Tournament t JOIN FETCH t.court c WHERE t.startsAt >= :now ORDER BY t.startsAt ASC")
    List<Tournament> findUpcomingTournaments(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM Tournament t JOIN FETCH t.court c ORDER BY t.startsAt DESC")
    List<Tournament> findAllWithCourtOrderByStartsAtDesc();
}
