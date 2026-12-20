package fr._42.transcendence.tournamentservice.repository.jpa;

import fr._42.transcendence.tournamentservice.domain.Match;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import jakarta.persistence.EntityManager;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Propagation;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

@Repository
public class MatchJpaAdapter implements MatchRepository {

    private final MatchJpaRepository repository;
    private final TransactionTemplate transactionTemplate;
    private final EntityManager entityManager;

    public MatchJpaAdapter(
            MatchJpaRepository repository,
            PlatformTransactionManager transactionManager,
            EntityManager entityManager
    ) {
        this.repository = Objects.requireNonNull(repository);
        this.entityManager = Objects.requireNonNull(entityManager);
        this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> findByTournamentId(long tournamentId) {
        List<MatchEntity> entities =
                repository.findByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        return toDomainList(entities);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Match> findByTournamentIdForUpdate(long tournamentId) {
        return toDomainList(lockedBracket(tournamentId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Match> findById(long tournamentId, long matchId) {
        return findByTournamentId(tournamentId).stream()
                .filter(match -> match.id() == matchId)
                .findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByTournamentId(long tournamentId) {
        return repository.existsByTournament_Id(tournamentId);
    }

    @Override
    public boolean saveBracketIfAbsent(long tournamentId, List<Match> matches) {
        Objects.requireNonNull(matches, "La lista de partidos es obligatoria");
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("El cuadro debe contener al menos un partido");
        }
        for (Match match : matches) {
            if (match.tournamentId() != tournamentId) {
                throw new IllegalArgumentException("Todos los partidos deben pertenecer al torneo indicado");
            }
        }

        try {
            return Boolean.TRUE.equals(transactionTemplate.execute(status -> insertBracket(tournamentId, matches)));
        } catch (DataIntegrityViolationException e) {
            // Otra instancia generó el cuadro a la vez
            return false;
        }
    }

    private boolean insertBracket(long tournamentId, List<Match> matches) {
        if (repository.existsByTournament_Id(tournamentId)) {
            return false;
        }

        // De la última ronda a la primera, para conocer el ID real del siguiente partido
        List<Match> descending = matches.stream()
                .sorted(Comparator.comparingInt(Match::roundNumber).reversed()
                        .thenComparing(Comparator.comparingInt(Match::positionInRound).reversed()))
                .toList();

        Map<Long, Long> dbIdsByDomainId = new HashMap<>();
        for (Match match : descending) {
            Long nextDbId = match.nextMatchId().isPresent()
                    ? dbIdsByDomainId.get(match.nextMatchId().getAsLong())
                    : null;
            if (match.nextMatchId().isPresent() && nextDbId == null) {
                throw new IllegalArgumentException("El cuadro contiene un enlace a un partido inexistente");
            }

            MatchEntity saved = repository.saveAndFlush(new MatchEntity(
                    null,
                    entityManager.getReference(Inscription.class, tournamentId),
                    match.roundNumber(),
                    match.positionInRound(),
                    match.participant1Id().map(id -> Long.valueOf(id.value())).orElse(null),
                    match.participant2Id().map(id -> Long.valueOf(id.value())).orElse(null),
                    null,
                    nextDbId
            ));
            if (dbIdsByDomainId.put(match.id(), saved.getId()) != null) {
                throw new IllegalArgumentException("El cuadro contiene IDs de partido duplicados");
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean saveResultIfUnplayed(Match match) {
        Objects.requireNonNull(match, "El partido es obligatorio");
        if (match.winner().isEmpty()) {
            throw new IllegalArgumentException("El partido debe incluir un ganador");
        }

        List<MatchEntity> entities = lockedBracket(match.tournamentId());
        Map<Long, Long> domainIds = domainIdsByDbId(entities);
        MatchEntity current = entityByDomainId(entities, match.id());
        if (current == null || current.getWinner() != null) {
            return false;
        }

        Match currentMatch = toDomain(current, domainIds);
        if (!hasSameMatchDetails(currentMatch, match)) {
            return false;
        }

        current.setWinner(Long.valueOf(match.winner().orElseThrow().value()));
        return true;
    }

    @Override
    @Transactional
    public ResultAdvanceOutcome recordResultAndAdvance(Match matchWithScore) {
        Objects.requireNonNull(matchWithScore, "El partido con resultado es obligatorio");

        List<MatchEntity> entities = lockedBracket(matchWithScore.tournamentId());
        Map<Long, Long> domainIds = domainIdsByDbId(entities);
        MatchEntity current = entityByDomainId(entities, matchWithScore.id());
        if (current == null) {
            return ResultAdvanceOutcome.MATCH_NOT_FOUND;
        }
        if (current.getWinner() != null) {
            return ResultAdvanceOutcome.ALREADY_PLAYED;
        }
        if (current.getParticipantA() == null || current.getParticipantB() == null) {
            return ResultAdvanceOutcome.NOT_READY_TO_PLAY;
        }

        Match currentMatch = toDomain(current, domainIds);
        if (!hasSameMatchIdentity(currentMatch, matchWithScore)
                || matchWithScore.winner().isEmpty()) {
            return ResultAdvanceOutcome.NOT_READY_TO_PLAY;
        }

        ParticipantId winner = matchWithScore.winner().orElseThrow();
        Long winnerId = Long.valueOf(winner.value());

        if (current.getNextMatchId() != null) {
            MatchEntity next = entities.stream()
                    .filter(entity -> entity.getId().equals(current.getNextMatchId()))
                    .findFirst()
                    .orElse(null);
            if (next == null) {
                return ResultAdvanceOutcome.NEXT_MATCH_NOT_FOUND;
            }
            if (next.getWinner() != null) {
                return ResultAdvanceOutcome.NEXT_SLOT_OCCUPIED;
            }

            boolean advancesToA = current.getPositionInRound() % 2 == 1;
            Long target = advancesToA ? next.getParticipantA() : next.getParticipantB();
            Long other = advancesToA ? next.getParticipantB() : next.getParticipantA();
            if (target != null || winnerId.equals(other)) {
                return ResultAdvanceOutcome.NEXT_SLOT_OCCUPIED;
            }

            if (advancesToA) {
                next.setParticipantA(winnerId);
            } else {
                next.setParticipantB(winnerId);
            }
        }

        current.setWinner(winnerId);
        return ResultAdvanceOutcome.RECORDED;
    }

    private List<MatchEntity> lockedBracket(long tournamentId) {
        return repository.findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
    }

    private MatchEntity entityByDomainId(List<MatchEntity> entities, long domainId) {
        if (domainId < 1 || domainId > entities.size()) {
            return null;
        }
        return entities.get((int) domainId - 1);
    }

    private Map<Long, Long> domainIdsByDbId(List<MatchEntity> entities) {
        Map<Long, Long> domainIds = new HashMap<>();
        for (int i = 0; i < entities.size(); i++) {
            domainIds.put(entities.get(i).getId(), i + 1L);
        }
        return domainIds;
    }

    private List<Match> toDomainList(List<MatchEntity> entities) {
        Map<Long, Long> domainIds = domainIdsByDbId(entities);
        return entities.stream().map(entity -> toDomain(entity, domainIds)).toList();
    }

    private Match toDomain(MatchEntity entity, Map<Long, Long> domainIds) {
        return new Match(
                domainIds.get(entity.getId()),
                entity.getTournament().getId(),
                entity.getRoundNumber(),
                entity.getPositionInRound(),
                Optional.ofNullable(entity.getParticipantA()).map(id -> new ParticipantId(String.valueOf(id))),
                Optional.ofNullable(entity.getParticipantB()).map(id -> new ParticipantId(String.valueOf(id))),
                Optional.ofNullable(entity.getWinner()).map(id -> new ParticipantId(String.valueOf(id))),
                entity.getNextMatchId() == null
                        ? OptionalLong.empty()
                        : OptionalLong.of(domainIds.get(entity.getNextMatchId()))
        );
    }

    private boolean hasSameMatchIdentity(Match current, Match candidate) {
        return current.id() == candidate.id()
                && current.tournamentId() == candidate.tournamentId()
                && hasSameMatchDetails(current, candidate);
    }

    private boolean hasSameMatchDetails(Match current, Match candidate) {
        return current.roundNumber() == candidate.roundNumber()
                && current.positionInRound() == candidate.positionInRound()
                && current.participant1Id().equals(candidate.participant1Id())
                && current.participant2Id().equals(candidate.participant2Id())
                && current.nextMatchId().equals(candidate.nextMatchId());
    }
}
