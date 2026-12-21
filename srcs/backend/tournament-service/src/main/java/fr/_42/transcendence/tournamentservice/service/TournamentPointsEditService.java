package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import fr._42.transcendence.tournamentservice.dto.PointEntry;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import java.util.OptionalInt;
import java.time.Clock;
import java.util.stream.Stream;
import java.util.Optional;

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
            return invalid(Map.of("general", "El torneo no está en curso"));
        }
        if (entries.isEmpty()) {
            return invalid(Map.of("general", "No hay puntos que actualizar"));
        }

        List<MatchEntity> matches = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        OptionalInt openRound = matches.stream()
                .filter(match -> match.getWinner() == null)
                .mapToInt(MatchEntity::getRoundNumber)
                .min();

        Set<ParticipantId> playingInOpenRound = matches.stream()
                .filter(match -> match.getWinner() == null && openRound.isPresent() && match.getRoundNumber() == openRound.getAsInt())
                .flatMap(match -> Stream.of(match.getParticipantA(), match.getParticipantB()))
                .filter(Objects::nonNull)
                .map(userId -> new ParticipantId(String.valueOf(userId)))
                .collect(Collectors.toSet());

        if (round == null || openRound.isEmpty() || round != openRound.getAsInt()) {
            return invalid(Map.of("general", "La fase ya no está abierta"));
        }

        Set<ParticipantId> members = inscriptionUsersRepository.findByTournamentId(tournamentId).stream()
                .map(InscriptionUsers::getUserId)
                .map(userId -> new ParticipantId(String.valueOf(userId)))
                .collect(Collectors.toSet());
        Map<ParticipantId, PositionEntity> positions = positionRepository.findByTournament_Id(tournamentId).stream()
                .collect(Collectors.toMap(
                        position -> new ParticipantId(String.valueOf(position.getUserId())),
                        position -> position,
                        (a, b) -> a));

        Map<String, String> errors = new LinkedHashMap<>();
        Map<ParticipantId, Integer> newPoints = new LinkedHashMap<>();
        for (PointEntry entry : entries) {
            if (entry == null || entry.participantId() == null || entry.participantId().isBlank()) {
                errors.put("general", "Cada entrada debe indicar un participante");
                continue;
            }
            String key = entry.participantId();
            ParticipantId participantId = new ParticipantId(key);
            if (!members.contains(participantId)) {
                errors.put(key, "El participante no pertenece al torneo");
            } else if (!playingInOpenRound.contains(participantId)) {
                errors.put(key, "El participante no tiene un partido pendiente en la fase abierta");
            } else if (!positions.containsKey(participantId)) {
                errors.put(key, "El participante aún no tiene posición en el torneo");
            } else if (entry.points() == null || entry.points() < 0) {
                errors.put(key, "Los puntos deben ser un entero mayor o igual que 0");
            } else if (newPoints.putIfAbsent(participantId, entry.points()) != null) {
                errors.put(key, "Participante repetido en la petición");
            }
        }
        if (!errors.isEmpty()) {
            return invalid(errors);
        }

        List<PositionEntity> updated = new ArrayList<>(newPoints.size());
        newPoints.forEach((participantId, points) -> {
            PositionEntity position = positions.get(participantId);
            position.updatePlacementAndPoints(position.getIndexPlace(), points, true, round);
            updated.add(position);
        });
        positionRepository.saveAll(updated);
        return new Outcome(Status.UPDATED, Map.of());
    }

    private Outcome invalid(Map<String, String> errors) {
        return new Outcome(Status.INVALID, errors);
    }

    public enum Status { UPDATED, TOURNAMENT_NOT_FOUND, INVALID }

    public record Outcome(Status status, Map<String, String> errors) {
    }
}