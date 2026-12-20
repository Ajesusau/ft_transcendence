package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.Position;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@Service
public class TournamentPointsService {

    private static final Logger log = LoggerFactory.getLogger(TournamentPointsService.class);

    private final TournamentDrawService drawService;
    private final TournamentResultService resultService;
    private final PositionRepository positionRepository;
    private final ParticipantRepository participantRepository;
    private final TournamentRepository tournamentRepository;
    private final MatchRepository matchRepository;
    private final TransactionTemplate transactionTemplate;

    public TournamentPointsService(
            TournamentDrawService drawService,
            TournamentResultService resultService,
            PositionRepository positionRepository,
            ParticipantRepository participantRepository,
            TournamentRepository tournamentRepository,
            MatchRepository matchRepository,
            TransactionTemplate transactionTemplate
    ) {
        this.drawService = Objects.requireNonNull(drawService);
        this.resultService = Objects.requireNonNull(resultService);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.participantRepository = Objects.requireNonNull(participantRepository);
        this.tournamentRepository = Objects.requireNonNull(tournamentRepository);
        this.matchRepository = Objects.requireNonNull(matchRepository);
        this.transactionTemplate = Objects.requireNonNull(transactionTemplate);
    }

    @Transactional
    public TournamentDrawService.DrawOutcome drawAndInitialize(long tournamentId, Instant now, Random random) {
        TournamentDrawService.DrawOutcome outcome = drawService.drawIfReady(tournamentId, now, random);
        if (outcome == TournamentDrawService.DrawOutcome.GENERATED) {
            initializePositions(tournamentId);
        }
        return outcome;
    }

    @Transactional
    public TournamentResultService.Result registerResult(long tournamentId, long matchId) {
        return resultService.registerResult(tournamentId, matchId);
    }

    public void drawReadyTournaments(Instant now) {
        for (Long tournamentId : tournamentRepository.findAllIds()) {
            if (matchRepository.existsByTournamentId(tournamentId)) {
                continue;
            }
            try {
                TournamentDrawService.DrawOutcome outcome = transactionTemplate.execute(
                        status -> drawAndInitialize(tournamentId, now, new Random()));
                if (outcome == TournamentDrawService.DrawOutcome.GENERATED) {
                    log.info("Sorteo generado para el torneo {}", tournamentId);
                }
            } catch (RuntimeException e) {
                log.error("Error al sortear el torneo {}", tournamentId, e);
            }
        }
    }

    private void initializePositions(long tournamentId) {
        if (!positionRepository.findByTournamentId(tournamentId).isEmpty()) {
            return;
        }
        List<Participant> participants = participantRepository.findByTournamentId(tournamentId).stream()
                .sorted(Comparator.comparing(participant -> participant.id().value()))
                .toList();
        List<Position> positions = new ArrayList<>(participants.size());
        for (int index = 0; index < participants.size(); index++) {
            positions.add(new Position(
                    0,
                    tournamentId,
                    participants.get(index).id(),
                    index + 1,
                    0
            ));
        }
        positionRepository.saveAll(positions);
    }
}
