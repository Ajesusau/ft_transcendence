package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.domain.Tournament;

import java.util.List;
import java.util.Optional;

public interface TournamentRepository {

    Optional<Tournament> findById(long id);

    List<Tournament> findAll();

    List<Long> findAllIds();
}
