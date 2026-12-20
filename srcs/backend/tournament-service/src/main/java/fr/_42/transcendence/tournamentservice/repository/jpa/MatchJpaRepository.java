package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface MatchJpaRepository extends JpaRepository<MatchEntity, Long> {

    List<MatchEntity> findByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<MatchEntity> findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(Long tournamentId);

    boolean existsByTournament_Id(Long tournamentId);
}
