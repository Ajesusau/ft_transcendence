package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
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
    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final InscriptionRepository inscriptionRepository;
    private final MatchRepository matchRepository;
    private final TransactionTemplate transactionTemplate;

    public TournamentPointsService(
            TournamentDrawService drawService,
            TournamentResultService resultService,
            PositionRepository positionRepository,
            InscriptionUsersRepository inscriptionUsersRepository,
            InscriptionRepository inscriptionRepository,
            MatchRepository matchRepository,
            TransactionTemplate transactionTemplate
    ) {
        this.drawService = Objects.requireNonNull(drawService);
        this.resultService = Objects.requireNonNull(resultService);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.inscriptionUsersRepository = Objects.requireNonNull(inscriptionUsersRepository);
        this.inscriptionRepository = Objects.requireNonNull(inscriptionRepository);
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
        List<Long> candidateIds = inscriptionRepository.findAll().stream()
                .filter(inscription -> !now.isBefore(inscription.getInscriptionEventFinalTime()))
                .map(Inscription::getId)
                .toList();
        for (Long tournamentId : candidateIds) {
            if (matchRepository.existsByTournament_Id(tournamentId)) {
                continue;
            }
            try {
                TournamentDrawService.DrawOutcome outcome = transactionTemplate.execute(
                        status -> drawAndInitialize(tournamentId, now, new Random()));
                if (outcome == TournamentDrawService.DrawOutcome.GENERATED) {
                    log.info("Sorteo generado para el torneo {}", tournamentId);
                }
            } catch (DataIntegrityViolationException e) {
                log.info("El torneo {} ya fue sorteado por otra instancia", tournamentId);
            } catch (RuntimeException e) {
                log.error("Error al sortear el torneo {}", tournamentId, e);
            }
        }
    }

    private void initializePositions(long tournamentId) {
        if (!positionRepository.findByTournament_Id(tournamentId).isEmpty()) {
            return;
        }
        List<Long> participants = inscriptionUsersRepository.findByTournamentId(tournamentId).stream()
                .map(InscriptionUsers::getUserId)
                .sorted(Comparator.comparing(String::valueOf))
                .toList();
        Inscription tournament = inscriptionRepository.getReferenceById(tournamentId);
        List<PositionEntity> positions = new ArrayList<>(participants.size());
        for (int index = 0; index < participants.size(); index++) {
            positions.add(new PositionEntity(null, tournament, participants.get(index), index + 1, 0, false, null));
        }
        positionRepository.saveAll(positions);
    }
}
