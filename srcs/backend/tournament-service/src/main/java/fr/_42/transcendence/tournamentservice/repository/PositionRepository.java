package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.domain.Position;

import java.util.List;
import java.util.Optional;

public interface PositionRepository {

    List<Position> findByTournamentId(long tournamentId);

    Optional<Position> findByTournamentIdAndParticipantId(long tournamentId, ParticipantId participantId);

    void saveAll(List<Position> positions);
}
