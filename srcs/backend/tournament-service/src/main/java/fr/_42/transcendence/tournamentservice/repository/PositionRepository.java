package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PositionRepository extends JpaRepository<Position, Long> {

    List<Position> findByTournament_Id(Long tournamentId);

    Optional<Position> findByTournament_IdAndUserId(Long tournamentId, Long userId);
}
