package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Match;
import fr._42.transcendence.tournamentservice.entity.Position;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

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

    private Map<Long, Position> positionsByUser(long tournamentId) {
        return positionRepository.findByTournament_Id(tournamentId).stream()
                .collect(Collectors.toMap(Position::getUserId, position -> position, (a, b) -> a));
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

        List<Match> all = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        List<Match> roundMatches = all.stream()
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

        Map<Long, Position> positions = positionsByUser(tournamentId);
        List<Long> resolved = new ArrayList<>();
        Map<Long, Result> pending = new LinkedHashMap<>();
        for (Match match : roundMatches) {
            if (match.getWinner() != null) {
                continue;
            }
            Result result = resolveMatch(all, positions, match.getId());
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

        List<Match> lockedMatches = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        return resolveMatch(lockedMatches, positionsByUser(tournamentId), matchId);
    }

    private Result resolveMatch(
            List<Match> lockedMatches,
            Map<Long, Position> positions,
            long matchId
    ) {
        Match match = lockedMatches.stream()
                .filter(candidate -> candidate.getId() == matchId)
                .findFirst()
                .orElse(null);
        if (match == null) {
            return Result.MATCH_NOT_FOUND;
        }
        if (match.getWinner() != null) {
            return Result.ALREADY_PLAYED;
        }
        boolean previousRoundOpen = lockedMatches.stream()
                .anyMatch(previous -> previous.getRoundNumber() < match.getRoundNumber()
                        && previous.getWinner() == null);
        if (previousRoundOpen) {
            return Result.NOT_READY_TO_PLAY;
        }

        Long p1 = match.getParticipantA();
        Long p2 = match.getParticipantB();
        Long winner;
        if (p1 == null && p2 == null) {
            match.setWinner(0L);
            return Result.RECORDED;
        } else if (p1 == null || p2 == null) {
            winner = p1 != null ? p1 : p2;
        } else {
            Position position1 = positions.get(p1);
            Position position2 = positions.get(p2);
            if (position1 == null || position2 == null
                    || !position1.isPointsEntered() || !position2.isPointsEntered()
                    || !Objects.equals(position1.getPointsRound(), match.getRoundNumber())
                    || !Objects.equals(position2.getPointsRound(), match.getRoundNumber())) {
                return Result.POINTS_PENDING;
            }
            int points1 = position1.getPoints();
            int points2 = position2.getPoints();
            if (points1 == points2) {
                return Result.TIE;
            }
            winner = points1 > points2 ? p1 : p2;
        }

        if (match.getNextMatchId() != null) {
            Match next = lockedMatches.stream()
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