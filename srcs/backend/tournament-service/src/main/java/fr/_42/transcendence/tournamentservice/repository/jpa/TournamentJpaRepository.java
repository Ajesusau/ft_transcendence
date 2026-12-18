package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.entity.TournamentEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface TournamentJpaRepository extends Repository<TournamentEntity, Long> {

    Optional<TournamentEntity> findById(Long id);

    List<TournamentEntity> findAll();
}
