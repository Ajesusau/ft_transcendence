package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Match;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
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

    private Optional<PositionEntity> positionOf(long tournamentId, ParticipantId participantId) {
        return positionRepository.findByTournament_IdAndUserId(tournamentId, Long.valueOf(participantId.value()));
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

        List<Match> all = matchRepository.findByTournamentIdForUpdate(tournamentId);
        List<Match> roundMatches = all.stream()
                .filter(match -> match.roundNumber() == round)
                .sorted(Comparator.comparingInt(Match::positionInRound))
                .toList();
        if (roundMatches.isEmpty()) {
            return CloseRoundOutcome.failed(CloseRoundStatus.ROUND_NOT_FOUND);
        }
        boolean previousOpen = all.stream()
                .anyMatch(match -> match.roundNumber() == round - 1 && match.winner().isEmpty());
        if (previousOpen) {
            return CloseRoundOutcome.failed(CloseRoundStatus.PREVIOUS_ROUND_OPEN);
        }
        if (roundMatches.stream().allMatch(match -> match.winner().isPresent())) {
            return CloseRoundOutcome.failed(CloseRoundStatus.ROUND_ALREADY_CLOSED);
        }

        List<Long> resolved = new ArrayList<>();
        Map<Long, Result> pending = new LinkedHashMap<>();
        for (Match match : roundMatches) {
            if (match.winner().isPresent()) {
                continue;
            }
            Result result = resolveMatch(tournamentId, all, match.id());
            if (result == Result.RECORDED) {
                resolved.add(match.id());
            } else {
                pending.put(match.id(), result);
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

        List<Match> lockedMatches = matchRepository.findByTournamentIdForUpdate(tournamentId);
        return resolveMatch(tournamentId, lockedMatches, matchId);
    }

    private Result resolveMatch(long tournamentId, List<Match> lockedMatches, long matchId) {
        Optional<Match> matchResult = lockedMatches.stream()
                .filter(match -> match.id() == matchId)
                .findFirst();
        if (matchResult.isEmpty()) {
            return Result.MATCH_NOT_FOUND;
        }

        Match match = matchResult.orElseThrow();
        if (match.winner().isPresent()) {
            return Result.ALREADY_PLAYED;
        }
        if (match.participant1Id().isEmpty() || match.participant2Id().isEmpty()) {
            return Result.NOT_READY_TO_PLAY;
        }
        boolean previousRoundOpen = lockedMatches.stream()
                .anyMatch(previous -> previous.roundNumber() < match.roundNumber()
                        && previous.winner().isEmpty());

        if (previousRoundOpen) {
            return Result.NOT_READY_TO_PLAY;
        }

        ParticipantId p1 = match.participant1Id().orElseThrow();
        ParticipantId p2 = match.participant2Id().orElseThrow();

        Optional<PositionEntity> position1 = positionOf(tournamentId, p1);
        Optional<PositionEntity> position2 = positionOf(tournamentId, p2);
        if (position1.isEmpty() || position2.isEmpty()
                || !position1.get().isPointsEntered() || !position2.get().isPointsEntered()
                || !Objects.equals(position1.get().getPointsRound(), match.roundNumber())
                || !Objects.equals(position2.get().getPointsRound(), match.roundNumber())) {
            return Result.POINTS_PENDING;
        }
        int points1 = position1.get().getPoints();
        int points2 = position2.get().getPoints();
        if (points1 == points2) {
            return Result.TIE;
        }
        ParticipantId winner = points1 > points2 ? p1 : p2;

        Match matchWithWinner = new Match(
                match.id(),
                match.tournamentId(),
                match.roundNumber(),
                match.positionInRound(),
                match.participant1Id(),
                match.participant2Id(),
                Optional.of(winner),
                match.nextMatchId()
        );

        return switch (matchRepository.recordResultAndAdvance(matchWithWinner)) {
            case RECORDED -> Result.RECORDED;
            case MATCH_NOT_FOUND -> Result.MATCH_NOT_FOUND;
            case NOT_READY_TO_PLAY -> Result.NOT_READY_TO_PLAY;
            case ALREADY_PLAYED -> Result.ALREADY_PLAYED;
            case NEXT_MATCH_NOT_FOUND -> Result.NEXT_MATCH_NOT_FOUND;
            case NEXT_SLOT_OCCUPIED -> Result.NEXT_SLOT_OCCUPIED;
        };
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