package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PositionJpaRepository extends JpaRepository<PositionEntity, Long> {

    List<PositionEntity> findByTournament_Id(Long tournamentId);

    Optional<PositionEntity> findByTournament_IdAndUserId(Long tournamentId, Long userId);
}
