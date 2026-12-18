package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.domain.Participant;

import java.util.List;

public interface ParticipantRepository {

    List<Participant> findByTournamentId(long tournamentId);
}
