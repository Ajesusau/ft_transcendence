package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.domain.Tournament;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TournamentJpaAdapter implements TournamentRepository {

    private final InscriptionRepository inscriptionRepository;
    private final ParticipantRepository participantRepository;

    public TournamentJpaAdapter(
            InscriptionRepository inscriptionRepository,
            ParticipantRepository participantRepository
    ) {
        this.inscriptionRepository = inscriptionRepository;
        this.participantRepository = participantRepository;
    }

    @Override
    public Optional<Tournament> findById(long id) {
        return inscriptionRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Tournament> findAll() {
        return inscriptionRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Long> findAllIds() {
        return inscriptionRepository.findAll().stream()
                .map(Inscription::getId)
                .toList();
    }

    private Tournament toDomain(Inscription entity) {
        return new Tournament(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreationEventTime(),
                entity.getInitEventTime(),
                entity.getInscriptionEventFinalTime(),
                Inscription.MAX_CAPACITY,
                participantRepository.findByTournamentId(entity.getId())
        );
    }
}
