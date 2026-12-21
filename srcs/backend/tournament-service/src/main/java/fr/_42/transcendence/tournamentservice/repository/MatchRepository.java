package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.entity.Match;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Match> findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    boolean existsByTournament_Id(Long tournamentId);
}
