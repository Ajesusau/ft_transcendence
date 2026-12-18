package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.entity.TournamentUserEntity;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface TournamentUserJpaRepository extends Repository<TournamentUserEntity, Long> {

    List<TournamentUserEntity> findByTournament(Long tournament);
}
