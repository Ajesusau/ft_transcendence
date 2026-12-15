package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Match;
import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.domain.Position;
import fr._42.transcendence.tournamentservice.domain.Tournament;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.BracketMatchResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.BracketRoundResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.ParticipantResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.RankingEntryResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentBracketResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentDetailsResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentRankingResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentStateResponse;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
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

    private final TournamentRepository tournamentRepository;
    private final ParticipantRepository participantRepository;
    private final MatchRepository matchRepository;
    private final TournamentStateService tournamentStateService;
    private final TournamentRankingService tournamentRankingService;
    private final Clock clock;

    public TournamentReadService(
            TournamentRepository tournamentRepository,
            ParticipantRepository participantRepository,
            MatchRepository matchRepository,
            TournamentStateService tournamentStateService,
            TournamentRankingService tournamentRankingService,
            Clock clock
    ) {
        this.tournamentRepository = Objects.requireNonNull(tournamentRepository);
        this.participantRepository = Objects.requireNonNull(participantRepository);
        this.matchRepository = Objects.requireNonNull(matchRepository);
        this.tournamentStateService = Objects.requireNonNull(tournamentStateService);
        this.tournamentRankingService = Objects.requireNonNull(tournamentRankingService);
        this.clock = Objects.requireNonNull(clock);
    }

    public TournamentDetailsResponse getDetails(long tournamentId) {
        Tournament tournament = requireTournament(tournamentId);
        List<ParticipantResponse> participants = participantRepository.findByTournamentId(tournamentId).stream()
                .map(this::toParticipantResponse)
                .toList();

        return new TournamentDetailsResponse(
                tournament.id(),
                tournament.name(),
                tournament.description(),
                tournament.location(),
                tournament.creationTime(),
                tournament.initTime(),
                tournament.inscriptionFinalTime(),
                tournament.capacity(),
                participants
        );
    }

    public TournamentStateResponse getState(long tournamentId) {
        requireTournament(tournamentId);
        TournamentStateService.TournamentStateView state = tournamentStateService
                .getState(tournamentId, clock.instant())
                .orElseThrow(() -> new TournamentNotFoundException(tournamentId));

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
        List<Position> ranking = tournamentRankingService.getRanking(tournamentId)
                .orElseThrow(() -> new TournamentNotFoundException(tournamentId));

        Map<ParticipantId, Integer> stages = computeStages(matchRepository.findByTournamentId(tournamentId));
        ToIntFunction<Position> stageOf = position -> stages.getOrDefault(position.participantId(), 0);

        List<Position> ordered = new ArrayList<>(ranking);
        ordered.sort(Comparator.comparingInt(stageOf).reversed()
                .thenComparing(Comparator.comparingInt(Position::points).reversed()));

        List<RankingEntryResponse> entries = ordered.stream()
                .map(position -> {
                    ParticipantResponse participant = participantResponses.get(position.participantId());
                    String participantName = participant == null
                            ? position.participantId().value()
                            : participant.name();
                    int rank = 1 + (int) ordered.stream()
                            .filter(other -> stageOf.applyAsInt(other) > stageOf.applyAsInt(position)
                                    || (stageOf.applyAsInt(other) == stageOf.applyAsInt(position)
                                    && other.points() > position.points()))
                            .count();
                    return new RankingEntryResponse(
                            position.participantId().value(),
                            participantName,
                            position.indexPlace(),
                            position.points(),
                            position.pointsEntered(),
                            position.pointsRound(),
                            rank
                    );
                })
                .toList();
        return new TournamentRankingResponse(entries);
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

    private Tournament requireTournament(long tournamentId) {
        return tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new TournamentNotFoundException(tournamentId));
    }

    private Map<ParticipantId, ParticipantResponse> participantResponsesById(long tournamentId) {
        Map<ParticipantId, ParticipantResponse> participantResponses = new HashMap<>();
        for (Participant participant : participantRepository.findByTournamentId(tournamentId)) {
            participantResponses.putIfAbsent(participant.id(), toParticipantResponse(participant));
        }
        return participantResponses;
    }

    private ParticipantResponse toParticipantResponse(Participant participant) {
        return new ParticipantResponse(
                participant.id().value(),
                participant.name() == null ? "Participante" : participant.name()
        );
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

    public static final class TournamentNotFoundException extends RuntimeException {
        public TournamentNotFoundException(long tournamentId) {
            super("No existe el torneo con id " + tournamentId);
        }
    }
}
