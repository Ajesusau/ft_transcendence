package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.domain.Tournament;
import fr._42.transcendence.tournamentservice.entity.TournamentEntity;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("!dev & !mock")
public class TournamentJpaAdapter implements TournamentRepository {

    private static final int MAX_CAPACITY = 16;

    private final TournamentJpaRepository tournamentJpaRepository;
    private final ParticipantRepository participantRepository;

    public TournamentJpaAdapter(
            TournamentJpaRepository tournamentJpaRepository,
            ParticipantRepository participantRepository
    ) {
        this.tournamentJpaRepository = tournamentJpaRepository;
        this.participantRepository = participantRepository;
    }

    @Override
    public Optional<Tournament> findById(long id) {
        return tournamentJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Tournament> findAll() {
        return tournamentJpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private Tournament toDomain(TournamentEntity entity) {
        return new Tournament(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getLocation(),
                entity.getCreationTime(),
                entity.getInitTime(),
                entity.getInscriptionFinalTime(),
                MAX_CAPACITY,
                participantRepository.findByTournamentId(entity.getId())
        );
    }
}
