package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Match;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.dto.BracketMatchResponse;
import fr._42.transcendence.tournamentservice.dto.BracketRoundResponse;
import fr._42.transcendence.tournamentservice.dto.ParticipantResponse;
import fr._42.transcendence.tournamentservice.dto.RankingEntryResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentBracketResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentDetailsResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentRankingResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentStateResponse;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.exception.InscriptionNotFoundException;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.ToIntFunction;

@Service
public class TournamentReadService {

    private final InscriptionRepository inscriptionRepository;
    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final MatchRepository matchRepository;
    private final TournamentStateService tournamentStateService;
    private final TournamentRankingService tournamentRankingService;
    private final Clock clock;

    public TournamentReadService(
            InscriptionRepository inscriptionRepository,
            InscriptionUsersRepository inscriptionUsersRepository,
            MatchRepository matchRepository,
            TournamentStateService tournamentStateService,
            TournamentRankingService tournamentRankingService,
            Clock clock
    ) {
        this.inscriptionRepository = Objects.requireNonNull(inscriptionRepository);
        this.inscriptionUsersRepository = Objects.requireNonNull(inscriptionUsersRepository);
        this.matchRepository = Objects.requireNonNull(matchRepository);
        this.tournamentStateService = Objects.requireNonNull(tournamentStateService);
        this.tournamentRankingService = Objects.requireNonNull(tournamentRankingService);
        this.clock = Objects.requireNonNull(clock);
    }

    public TournamentDetailsResponse getDetails(long tournamentId) {
        Inscription tournament = requireTournament(tournamentId);
        List<ParticipantResponse> participants = inscriptionUsersRepository.findByTournamentId(tournamentId).stream()
                .map(this::toParticipantResponse)
                .toList();

        return new TournamentDetailsResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getDescription(),
                tournament.getCreationEventTime(),
                tournament.getInitEventTime(),
                tournament.getInscriptionEventFinalTime(),
                Inscription.MAX_CAPACITY,
                participants
        );
    }

    public TournamentStateResponse getState(long tournamentId) {
        requireTournament(tournamentId);
        TournamentStateService.TournamentStateView state = tournamentStateService
                .getState(tournamentId, clock.instant())
                .orElseThrow(() -> tournamentNotFound(tournamentId));

        return new TournamentStateResponse(
                state.enrolledParticipants(),
                state.capacity(),
                state.registrationOpen(),
                state.readyForDraw(),
                state.status().name()
        );
    }

    public TournamentBracketResponse getBracket(long tournamentId) {
        requireTournament(tournamentId);
        Map<ParticipantId, ParticipantResponse> participantResponses =
                participantResponsesById(tournamentId);
        Map<Integer, List<Match>> matchesByRound = new TreeMap<>();

        matchRepository.findByTournamentId(tournamentId).stream()
                .sorted(Comparator.comparingInt(Match::roundNumber)
                        .thenComparingInt(Match::positionInRound))
                .forEach(match -> matchesByRound
                        .computeIfAbsent(match.roundNumber(), round -> new ArrayList<>())
                        .add(match));

        List<BracketRoundResponse> rounds = matchesByRound.entrySet().stream()
                .map(entry -> new BracketRoundResponse(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(match -> toBracketMatchResponse(match, participantResponses))
                                .toList()
                ))
                .toList();
        return new TournamentBracketResponse(rounds);
    }

    public TournamentRankingResponse getRanking(long tournamentId) {
        requireTournament(tournamentId);
        Map<ParticipantId, ParticipantResponse> participantResponses =
                participantResponsesById(tournamentId);
        List<PositionEntity> ranking = tournamentRankingService.getRanking(tournamentId)
                .orElseThrow(() -> tournamentNotFound(tournamentId));

        Map<ParticipantId, Integer> stages = computeStages(matchRepository.findByTournamentId(tournamentId));
        ToIntFunction<PositionEntity> stageOf = position -> stages.getOrDefault(participantIdOf(position), 0);

        List<PositionEntity> ordered = new ArrayList<>(ranking);
        ordered.sort(Comparator.comparingInt(stageOf).reversed()
                .thenComparing(Comparator.comparingInt(PositionEntity::getPoints).reversed()));

        List<RankingEntryResponse> entries = ordered.stream()
                .map(position -> {
                    ParticipantId participantId = participantIdOf(position);
                    ParticipantResponse participant = participantResponses.get(participantId);
                    String participantName = participant == null
                            ? participantId.value()
                            : participant.name();
                    int rank = 1 + (int) ordered.stream()
                            .filter(other -> stageOf.applyAsInt(other) > stageOf.applyAsInt(position)
                                    || (stageOf.applyAsInt(other) == stageOf.applyAsInt(position)
                                    && other.getPoints() > position.getPoints()))
                            .count();
                    return new RankingEntryResponse(
                            participantId.value(),
                            participantName,
                            position.getIndexPlace(),
                            position.getPoints(),
                            position.isPointsEntered(),
                            position.getPointsRound(),
                            rank
                    );
                })
                .toList();
        return new TournamentRankingResponse(entries);
    }

    private ParticipantId participantIdOf(PositionEntity position) {
        return new ParticipantId(String.valueOf(position.getUserId()));
    }

    private Map<ParticipantId, Integer> computeStages(List<Match> matches) {
        int lastRound = matches.stream().mapToInt(Match::roundNumber).max().orElse(0);
        Map<ParticipantId, Integer> stages = new HashMap<>();
        for (Match match : matches) {
            match.participant1Id().ifPresent(id -> stages.putIfAbsent(id, lastRound + 1));
            match.participant2Id().ifPresent(id -> stages.putIfAbsent(id, lastRound + 1));
        }
        for (Match match : matches) {
            if (match.winner().isEmpty()) {
                continue;
            }
            ParticipantId winner = match.winner().get();
            match.participant1Id().filter(id -> !id.equals(winner))
                    .or(() -> match.participant2Id().filter(id -> !id.equals(winner)))
                    .ifPresent(loser -> stages.put(loser, match.roundNumber()));
            if (match.roundNumber() == lastRound) {
                stages.put(winner, lastRound + 2);
            }
        }
        return stages;
    }

    private Inscription requireTournament(long tournamentId) {
        return inscriptionRepository.findById(tournamentId)
                .orElseThrow(() -> tournamentNotFound(tournamentId));
    }

    private Map<ParticipantId, ParticipantResponse> participantResponsesById(long tournamentId) {
        Map<ParticipantId, ParticipantResponse> participantResponses = new HashMap<>();
        for (InscriptionUsers participant : inscriptionUsersRepository.findByTournamentId(tournamentId)) {
            ParticipantResponse response = toParticipantResponse(participant);
            participantResponses.putIfAbsent(new ParticipantId(response.id()), response);
        }
        return participantResponses;
    }

    private ParticipantResponse toParticipantResponse(InscriptionUsers participant) {
        return new ParticipantResponse(String.valueOf(participant.getUserId()), "Participante");
    }

    private BracketMatchResponse toBracketMatchResponse(
            Match match,
            Map<ParticipantId, ParticipantResponse> participantResponses
    ) {
        return new BracketMatchResponse(
                match.id(),
                match.positionInRound(),
                match.participant1Id().map(id -> participantResponse(id, participantResponses)).orElse(null),
                match.participant2Id().map(id -> participantResponse(id, participantResponses)).orElse(null),
                match.winner().map(ParticipantId::value).orElse(null)
        );
    }

    private ParticipantResponse participantResponse(
            ParticipantId participantId,
            Map<ParticipantId, ParticipantResponse> participantResponses
    ) {
        ParticipantResponse participant = participantResponses.get(participantId);
        return participant == null
                ? new ParticipantResponse(participantId.value(), participantId.value())
                : participant;
    }

    private static InscriptionNotFoundException tournamentNotFound(long tournamentId) {
        return new InscriptionNotFoundException("No existe el torneo con id " + tournamentId);
    }
}
