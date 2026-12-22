package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Match;
import fr._42.transcendence.tournamentservice.entity.Position;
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
                tournament.getLocation(),
                tournament.getCreationEventTime(),
                tournament.getInitEventTime(),
                tournament.getInscriptionEventFinalTime(),
                Inscription.MAX_CAPACITY,
                participants
        );
    }

    public TournamentStateResponse getState(long tournamentId) {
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
        Map<Long, ParticipantResponse> participantResponses =
                participantResponsesById(inscriptionUsersRepository.findByTournamentId(tournamentId));
        Map<Integer, List<Match>> matchesByRound = new TreeMap<>();

        matchRepository.findByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId)
                .forEach(match -> matchesByRound
                        .computeIfAbsent(match.getRoundNumber(), round -> new ArrayList<>())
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
        List<InscriptionUsers> participants = inscriptionUsersRepository.findByTournamentId(tournamentId);
        Map<Long, ParticipantResponse> participantResponses = participantResponsesById(participants);
        List<Position> ranking = tournamentRankingService.getRanking(tournamentId, participants);

        Map<Long, Integer> stages = computeStages(
                matchRepository.findByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId));
        ToIntFunction<Position> stageOf = position -> stages.getOrDefault(position.getUserId(), 0);

        List<Position> ordered = new ArrayList<>(ranking);
        ordered.sort(Comparator.comparingInt(stageOf).reversed()
                .thenComparing(Comparator.comparingInt(Position::getPoints).reversed()));

        List<RankingEntryResponse> entries = ordered.stream()
                .map(position -> {
                    String participantId = String.valueOf(position.getUserId());
                    ParticipantResponse participant = participantResponses.get(position.getUserId());
                    String participantName = participant == null
                            ? participantId
                            : participant.name();
                    int rank = 1 + (int) ordered.stream()
                            .filter(other -> stageOf.applyAsInt(other) > stageOf.applyAsInt(position)
                                    || (stageOf.applyAsInt(other) == stageOf.applyAsInt(position)
                                    && other.getPoints() > position.getPoints()))
                            .count();
                    return new RankingEntryResponse(
                            participantId,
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

    private Map<Long, Integer> computeStages(List<Match> matches) {
        int lastRound = matches.stream().mapToInt(Match::getRoundNumber).max().orElse(0);
        Map<Long, Integer> stages = new HashMap<>();
        for (Match match : matches) {
            if (match.getParticipantA() != null) {
                stages.putIfAbsent(match.getParticipantA(), lastRound + 1);
            }
            if (match.getParticipantB() != null) {
                stages.putIfAbsent(match.getParticipantB(), lastRound + 1);
            }
        }
        for (Match match : matches) {
            if (match.getWinner() == null) {
                continue;
            }
            Long winner = match.getWinner();
            Long loser = winner.equals(0L)
                    ? (match.getParticipantA() != null ? match.getParticipantA() : match.getParticipantB())
                    : (winner.equals(match.getParticipantA()) ? match.getParticipantB() : match.getParticipantA());
            if (loser != null) {
                stages.put(loser, match.getRoundNumber());
            }
            if (match.getRoundNumber() == lastRound) {
                stages.put(winner, lastRound + 2);
            }
        }
        return stages;
    }

    private Inscription requireTournament(long tournamentId) {
        return inscriptionRepository.findById(tournamentId)
                .orElseThrow(() -> tournamentNotFound(tournamentId));
    }

    private Map<Long, ParticipantResponse> participantResponsesById(List<InscriptionUsers> participants) {
        Map<Long, ParticipantResponse> participantResponses = new HashMap<>();
        for (InscriptionUsers participant : participants) {
            participantResponses.putIfAbsent(participant.getUserId(), toParticipantResponse(participant));
        }
        return participantResponses;
    }

    private ParticipantResponse toParticipantResponse(InscriptionUsers participant) {
        return new ParticipantResponse(String.valueOf(participant.getUserId()), "Participant");
    }

    private BracketMatchResponse toBracketMatchResponse(
            Match match,
            Map<Long, ParticipantResponse> participantResponses
    ) {
        return new BracketMatchResponse(
                match.getId(),
                match.getPositionInRound(),
                participantResponse(match.getParticipantA(), participantResponses),
                participantResponse(match.getParticipantB(), participantResponses),
                match.getWinner() == null ? null : String.valueOf(match.getWinner())
        );
    }

    private ParticipantResponse participantResponse(
            Long userId,
            Map<Long, ParticipantResponse> participantResponses
    ) {
        if (userId == null) {
            return null;
        }
        ParticipantResponse participant = participantResponses.get(userId);
        return participant == null
                ? new ParticipantResponse(String.valueOf(userId), String.valueOf(userId))
                : participant;
    }

    private static InscriptionNotFoundException tournamentNotFound(long tournamentId) {
        return new InscriptionNotFoundException("Tournament not found with id " + tournamentId);
    }
}
