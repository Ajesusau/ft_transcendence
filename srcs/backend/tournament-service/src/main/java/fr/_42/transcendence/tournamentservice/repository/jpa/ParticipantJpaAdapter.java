package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.entity.TournamentUserEntity;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Repository
@Profile("!dev & !mock")
public class ParticipantJpaAdapter implements ParticipantRepository {

    private final TournamentUserJpaRepository repository;

    public ParticipantJpaAdapter(TournamentUserJpaRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Participant> findByTournamentId(long tournamentId) {
        return repository.findByTournament(tournamentId).stream()
                .map(this::toDomain)
                .toList();
    }

    private Participant toDomain(TournamentUserEntity entity) {
    Long userId = Objects.requireNonNull(
            entity.getUserId(), "El inscrito no tiene user_id"
    );
    return new Participant(new ParticipantId(userId.toString()), null, null);
    }
}
