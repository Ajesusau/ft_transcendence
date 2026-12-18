package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.domain.Position;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Repository
@Profile("!dev & !mock")
public class PositionJpaAdapter implements PositionRepository {

    private final PositionJpaRepository repository;
    private final EntityManager entityManager;

    public PositionJpaAdapter(PositionJpaRepository repository, EntityManager entityManager) {
        this.repository = Objects.requireNonNull(repository);
        this.entityManager = Objects.requireNonNull(entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Position> findByTournamentId(long tournamentId) {
        return repository.findByTournament(tournamentId).stream()
                .map(this::toDomain)
                .sorted(Comparator.comparingInt(Position::indexPlace))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Position> findByTournamentIdAndParticipantId(
            long tournamentId,
            ParticipantId participantId
    ) {
        Objects.requireNonNull(participantId, "El identificador del participante es obligatorio");
        return repository.findByTournamentAndUser(tournamentId, participantId.value())
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public void saveAll(List<Position> positions) {
        Objects.requireNonNull(positions, "La lista de posiciones es obligatoria");

        Set<PositionKey> keys = new HashSet<>();
        for (Position position : positions) {
            Objects.requireNonNull(position, "La posición es obligatoria");
            PositionKey key = new PositionKey(position.tournamentId(), position.participantId());
            if (!keys.add(key)) {
                throw new IllegalArgumentException("Hay participantes duplicados en el lote de posiciones");
            }
        }

        List<PositionUpdate> updates = new ArrayList<>();
        List<PositionEntity> inserts = new ArrayList<>();
        Set<Long> newIds = new HashSet<>();

        for (Position position : positions) {
            Optional<PositionEntity> existing = repository.findByTournamentAndUser(
                    position.tournamentId(),
                    position.participantId().value()
            );

            if (existing.isPresent()) {
                updates.add(new PositionUpdate(existing.orElseThrow(), position));
            } else {
                if (!newIds.add(position.id()) || repository.existsById(position.id())) {
                    throw new IllegalArgumentException(
                            "El ID de una posición nueva ya existe o está repetido en el lote: " + position.id()
                    );
                }
                inserts.add(new PositionEntity(
                        position.id(),
                        position.tournamentId(),
                        position.participantId().value(),
                        position.indexPlace(),
                        position.points(),
                        position.pointsEntered(),
                        position.pointsRound()
                ));
            }
        }

        for (PositionUpdate update : updates) {
            update.entity().updatePlacementAndPoints(
                    update.position().indexPlace(),
                    update.position().points(),
                    update.position().pointsEntered(),
                    update.position().pointsRound()
            );
        }
        for (PositionEntity insert : inserts) {
            entityManager.persist(insert);
        }
    }

    private Position toDomain(PositionEntity entity) {
        return new Position(
                Objects.requireNonNull(entity.getId(), "El ID de la posición es obligatorio"),
                Objects.requireNonNull(entity.getTournament(), "El torneo es obligatorio"),
                new ParticipantId(entity.getUser()),
                Objects.requireNonNull(entity.getIndexPlace(), "La posición es obligatoria"),
                Objects.requireNonNull(entity.getPoints(), "Los puntos son obligatorios"),
                entity.isPointsEntered(),
                entity.getPointsRound()
        );
    }

    private record PositionKey(long tournamentId, ParticipantId participantId) {
    }

    private record PositionUpdate(PositionEntity entity, Position position) {
    }
}
