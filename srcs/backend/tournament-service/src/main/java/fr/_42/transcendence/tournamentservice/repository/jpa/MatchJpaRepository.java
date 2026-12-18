package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface MatchJpaRepository extends JpaRepository<MatchEntity, Long> {

    List<MatchEntity> findByTournamentIdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<MatchEntity> findWithLockByTournamentIdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    boolean existsByTournamentId(Long tournamentId);
}
