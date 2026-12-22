package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PositionRepository extends JpaRepository<Position, Long> {

    List<Position> findByTournament_Id(Long tournamentId);

    List<Position> findByUserId(Long userId);

    void deleteByUserId(Long userId);

}
