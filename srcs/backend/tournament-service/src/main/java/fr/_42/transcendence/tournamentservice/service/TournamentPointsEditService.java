package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Match;
import fr._42.transcendence.tournamentservice.dto.PointEntry;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.Position;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import java.util.OptionalInt;
import java.time.Clock;
import java.util.stream.Stream;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TournamentPointsEditService {

    private final InscriptionRepository inscriptionRepository;
    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final PositionRepository positionRepository;
    private final MatchRepository matchRepository;
    private final Clock clock; 
    private final TournamentStateService tournamentStateService;

    public TournamentPointsEditService(
            InscriptionRepository inscriptionRepository,
            InscriptionUsersRepository inscriptionUsersRepository,
            PositionRepository positionRepository,
            MatchRepository matchRepository,
            Clock clock,
            TournamentStateService tournamentStateService
    ) {
        this.inscriptionRepository = Objects.requireNonNull(inscriptionRepository);
        this.inscriptionUsersRepository = Objects.requireNonNull(inscriptionUsersRepository);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.matchRepository = Objects.requireNonNull(matchRepository);
        this.clock = Objects.requireNonNull(clock);
        this.tournamentStateService = Objects.requireNonNull(tournamentStateService);
    }

    @Transactional
    public Outcome updatePoints(long tournamentId, Integer round, List<PointEntry> entries) {
        if (!inscriptionRepository.existsById(tournamentId)) {
            return new Outcome(Status.TOURNAMENT_NOT_FOUND, Map.of());
        }
        TournamentStateService.TournamentStatus status = tournamentStateService
                .getState(tournamentId, clock.instant())
                .map(TournamentStateService.TournamentStateView::status)
                .orElse(null);
        if (status != TournamentStateService.TournamentStatus.STARTED) {
            return invalid(Map.of("general", "The tournament is not in progress"));
        }
        if (entries.isEmpty()) {
            return invalid(Map.of("general", "There are no points to update"));
        }

        List<Match> matches = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        OptionalInt openRound = matches.stream()
                .filter(match -> match.getWinner() == null)
                .mapToInt(Match::getRoundNumber)
                .min();

        Set<Long> playingInOpenRound = matches.stream()
                .filter(match -> match.getWinner() == null && openRound.isPresent() && match.getRoundNumber() == openRound.getAsInt())
                .flatMap(match -> Stream.of(match.getParticipantA(), match.getParticipantB()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (round == null || openRound.isEmpty() || round != openRound.getAsInt()) {
            return invalid(Map.of("general", "The round is no longer open"));
        }

        Set<Long> members = inscriptionUsersRepository.findByTournamentId(tournamentId).stream()
                .map(InscriptionUsers::getUserId)
                .collect(Collectors.toSet());
        Map<Long, Position> positions = positionRepository.findByTournament_Id(tournamentId).stream()
                .collect(Collectors.toMap(Position::getUserId, position -> position, (a, b) -> a));

        Map<String, String> errors = new LinkedHashMap<>();
        Map<Long, Integer> newPoints = new LinkedHashMap<>();
        for (PointEntry entry : entries) {
            if (entry == null || entry.participantId() == null || entry.participantId().isBlank()) {
                errors.put("general", "Each entry must specify a participant");
                continue;
            }
            String key = entry.participantId();
            Long participantId = parseUserId(key);
            if (participantId == null || !members.contains(participantId)) {
                errors.put(key, "The participant does not belong to the tournament");
            } else if (!playingInOpenRound.contains(participantId)) {
                errors.put(key, "The participant has no pending match in the open round");
            } else if (!positions.containsKey(participantId)) {
                errors.put(key, "The participant does not have a position in the tournament yet");
            } else if (entry.points() == null || entry.points() < 0) {
                errors.put(key, "Points must be an integer greater than or equal to 0");
            } else if (newPoints.putIfAbsent(participantId, entry.points()) != null) {
                errors.put(key, "Duplicate participant in the request");
            }
        }
        if (!errors.isEmpty()) {
            return invalid(errors);
        }

        List<Position> updated = new ArrayList<>(newPoints.size());
        newPoints.forEach((participantId, points) -> {
            Position position = positions.get(participantId);
            position.updatePlacementAndPoints(position.getIndexPlace(), points, true, round);
            updated.add(position);
        });
        positionRepository.saveAll(updated);
        return new Outcome(Status.UPDATED, Map.of());
    }

    private Long parseUserId(String value) {
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Outcome invalid(Map<String, String> errors) {
        return new Outcome(Status.INVALID, errors);
    }

    public enum Status { UPDATED, TOURNAMENT_NOT_FOUND, INVALID }

    public record Outcome(Status status, Map<String, String> errors) {
    }
}