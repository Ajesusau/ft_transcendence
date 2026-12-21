package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class TournamentResultService {

    private final InscriptionRepository inscriptionRepository;
    private final TournamentStateService tournamentStateService;
    private final MatchRepository matchRepository;
    private final PositionRepository positionRepository;
    private final Clock clock;

    public TournamentResultService(
            InscriptionRepository inscriptionRepository,
            TournamentStateService tournamentStateService,
            MatchRepository matchRepository,
            PositionRepository positionRepository,
            Clock clock
    ) {
        this.inscriptionRepository = Objects.requireNonNull(inscriptionRepository);
        this.tournamentStateService = Objects.requireNonNull(tournamentStateService);
        this.matchRepository = Objects.requireNonNull(matchRepository);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    private Optional<PositionEntity> positionOf(long tournamentId, Long userId) {
        return positionRepository.findByTournament_IdAndUserId(tournamentId, userId);
    }

    @Transactional
    public CloseRoundOutcome closeRound(long tournamentId, int round) {
        if (!inscriptionRepository.existsById(tournamentId)) {
            return CloseRoundOutcome.failed(CloseRoundStatus.TOURNAMENT_NOT_FOUND);
        }
        Optional<TournamentStateService.TournamentStateView> state =
                tournamentStateService.getState(tournamentId, clock.instant());
        if (state.isEmpty()) {
            return CloseRoundOutcome.failed(CloseRoundStatus.TOURNAMENT_NOT_FOUND);
        }
        if (state.orElseThrow().status() == TournamentStateService.TournamentStatus.CANCELLED) {
            return CloseRoundOutcome.failed(CloseRoundStatus.TOURNAMENT_CANCELLED);
        }
        if (state.orElseThrow().status() != TournamentStateService.TournamentStatus.STARTED) {
            return CloseRoundOutcome.failed(CloseRoundStatus.TOURNAMENT_NOT_STARTED);
        }

        List<MatchEntity> all = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        List<MatchEntity> roundMatches = all.stream()
                .filter(match -> match.getRoundNumber() == round)
                .toList();
        if (roundMatches.isEmpty()) {
            return CloseRoundOutcome.failed(CloseRoundStatus.ROUND_NOT_FOUND);
        }
        boolean previousOpen = all.stream()
                .anyMatch(match -> match.getRoundNumber() == round - 1 && match.getWinner() == null);
        if (previousOpen) {
            return CloseRoundOutcome.failed(CloseRoundStatus.PREVIOUS_ROUND_OPEN);
        }
        if (roundMatches.stream().allMatch(match -> match.getWinner() != null)) {
            return CloseRoundOutcome.failed(CloseRoundStatus.ROUND_ALREADY_CLOSED);
        }

        List<Long> resolved = new ArrayList<>();
        Map<Long, Result> pending = new LinkedHashMap<>();
        for (MatchEntity match : roundMatches) {
            if (match.getWinner() != null) {
                continue;
            }
            Result result = resolveMatch(tournamentId, all, match.getId());
            if (result == Result.RECORDED) {
                resolved.add(match.getId());
            } else {
                pending.put(match.getId(), result);
            }
        }
        return new CloseRoundOutcome(CloseRoundStatus.OK, resolved, pending);
    }

    @Transactional
    public Result registerResult(long tournamentId, long matchId) {
        if (!inscriptionRepository.existsById(tournamentId)) {
            return Result.TOURNAMENT_NOT_FOUND;
        }

        Optional<TournamentStateService.TournamentStateView> state =
                tournamentStateService.getState(tournamentId, clock.instant());
        if (state.isEmpty()) {
            return Result.TOURNAMENT_NOT_FOUND;
        }
        if (state.orElseThrow().status() == TournamentStateService.TournamentStatus.CANCELLED) {
            return Result.TOURNAMENT_CANCELLED;
        }
        if (state.orElseThrow().status() != TournamentStateService.TournamentStatus.STARTED) {
            return Result.TOURNAMENT_NOT_STARTED;
        }

        List<MatchEntity> lockedMatches = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        return resolveMatch(tournamentId, lockedMatches, matchId);
    }

    private Result resolveMatch(long tournamentId, List<MatchEntity> lockedMatches, long matchId) {
        MatchEntity match = lockedMatches.stream()
                .filter(candidate -> candidate.getId() == matchId)
                .findFirst()
                .orElse(null);
        if (match == null) {
            return Result.MATCH_NOT_FOUND;
        }
        if (match.getWinner() != null) {
            return Result.ALREADY_PLAYED;
        }
        if (match.getParticipantA() == null || match.getParticipantB() == null) {
            return Result.NOT_READY_TO_PLAY;
        }
        boolean previousRoundOpen = lockedMatches.stream()
                .anyMatch(previous -> previous.getRoundNumber() < match.getRoundNumber()
                        && previous.getWinner() == null);
        if (previousRoundOpen) {
            return Result.NOT_READY_TO_PLAY;
        }

        Long p1 = match.getParticipantA();
        Long p2 = match.getParticipantB();

        Optional<PositionEntity> position1 = positionOf(tournamentId, p1);
        Optional<PositionEntity> position2 = positionOf(tournamentId, p2);
        if (position1.isEmpty() || position2.isEmpty()
                || !position1.get().isPointsEntered() || !position2.get().isPointsEntered()
                || !Objects.equals(position1.get().getPointsRound(), match.getRoundNumber())
                || !Objects.equals(position2.get().getPointsRound(), match.getRoundNumber())) {
            return Result.POINTS_PENDING;
        }
        int points1 = position1.get().getPoints();
        int points2 = position2.get().getPoints();
        if (points1 == points2) {
            return Result.TIE;
        }
        Long winner = points1 > points2 ? p1 : p2;

        if (match.getNextMatchId() != null) {
            MatchEntity next = lockedMatches.stream()
                    .filter(candidate -> candidate.getId().equals(match.getNextMatchId()))
                    .findFirst()
                    .orElse(null);
            if (next == null) {
                return Result.NEXT_MATCH_NOT_FOUND;
            }
            if (next.getWinner() != null) {
                return Result.NEXT_SLOT_OCCUPIED;
            }

            boolean advancesToA = match.getPositionInRound() % 2 == 1;
            Long target = advancesToA ? next.getParticipantA() : next.getParticipantB();
            Long other = advancesToA ? next.getParticipantB() : next.getParticipantA();
            if (target != null || winner.equals(other)) {
                return Result.NEXT_SLOT_OCCUPIED;
            }

            if (advancesToA) {
                next.setParticipantA(winner);
            } else {
                next.setParticipantB(winner);
            }
        }

        match.setWinner(winner);
        return Result.RECORDED;
    }

    public enum CloseRoundStatus {
        OK,
        TOURNAMENT_NOT_FOUND,
        TOURNAMENT_NOT_STARTED,
        TOURNAMENT_CANCELLED,
        ROUND_NOT_FOUND,
        PREVIOUS_ROUND_OPEN,
        ROUND_ALREADY_CLOSED
    }

    public record CloseRoundOutcome(CloseRoundStatus status, List<Long> resolved, Map<Long, Result> pending) {

        static CloseRoundOutcome failed(CloseRoundStatus status) {
            return new CloseRoundOutcome(status, List.of(), Map.of());
        }
    }

    public enum Result {
        RECORDED,
        MATCH_NOT_FOUND,
        NOT_READY_TO_PLAY,
        ALREADY_PLAYED,
        TIE,
        TOURNAMENT_NOT_FOUND,
        TOURNAMENT_NOT_STARTED,
        TOURNAMENT_CANCELLED,
        NEXT_MATCH_NOT_FOUND,
        NEXT_SLOT_OCCUPIED,
        POINTS_PENDING
    }
}