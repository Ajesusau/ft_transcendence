package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Match;
import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Random;
import java.util.Set;

@Service
public class TournamentDrawService {

    private final TournamentStateService tournamentStateService;
    private final ParticipantRepository participantRepository;
    private final MatchRepository matchRepository;

    public TournamentDrawService(
            TournamentStateService tournamentStateService,
            ParticipantRepository participantRepository,
            MatchRepository matchRepository
    ) {
        this.tournamentStateService = tournamentStateService;
        this.participantRepository = participantRepository;
        this.matchRepository = matchRepository;
    }

    public DrawOutcome drawIfReady(long tournamentId, Instant now, Random random) {
        Objects.requireNonNull(random, "El generador aleatorio es obligatorio");

        Optional<TournamentStateService.TournamentStateView> stateResult =
                tournamentStateService.getState(tournamentId, now);
        if (stateResult.isEmpty()) {
            return DrawOutcome.NOT_FOUND;
        }

        TournamentStateService.TournamentStateView state = stateResult.orElseThrow();
        if (!state.readyForDraw()) {
            return DrawOutcome.NOT_READY;
        }
        if (matchRepository.existsByTournamentId(tournamentId)) {
            return DrawOutcome.ALREADY_EXISTS;
}

        List<Participant> participants = new ArrayList<>(
                participantRepository.findByTournamentId(tournamentId)
        );
        if (participants.size() != state.capacity()) {
            throw new IllegalStateException("El número de inscritos cambió durante la preparación del sorteo");
        }

        participants.sort(Comparator.comparing(participant -> participant.id().value()));
        Set<ParticipantId> uniqueParticipantIds = new HashSet<>(
                participants.stream().map(Participant::id).toList()
        );
        if (uniqueParticipantIds.size() != participants.size()) {
            throw new IllegalStateException("El torneo contiene identificadores de participante duplicados");
        }

        Collections.shuffle(participants, random);
        List<Match> bracket = createBracket(tournamentId, state.capacity(), participants);
        return matchRepository.saveBracketIfAbsent(tournamentId, bracket)
                ? DrawOutcome.GENERATED
                : DrawOutcome.ALREADY_EXISTS;
    }

    private List<Match> createBracket(long tournamentId, int capacity, List<Participant> shuffledParticipants) {
        List<RoundPlan> rounds = new ArrayList<>();
        int matchCount = capacity / 2;
        long nextMatchId = 1;

        while (matchCount > 0) {
            rounds.add(new RoundPlan(matchCount, nextMatchId));
            nextMatchId += matchCount;
            matchCount /= 2;
        }

        List<Match> matches = new ArrayList<>(capacity - 1);
        for (int roundIndex = 0; roundIndex < rounds.size(); roundIndex++) {
            RoundPlan round = rounds.get(roundIndex);
            boolean firstRound = roundIndex == 0;
            boolean finalRound = roundIndex == rounds.size() - 1;
            RoundPlan nextRound = finalRound ? null : rounds.get(roundIndex + 1);

            for (int position = 1; position <= round.matchCount(); position++) {
                long matchId = round.firstMatchId() + position - 1;
                OptionalLong nextMatch = finalRound
                        ? OptionalLong.empty()
                        : OptionalLong.of(nextRound.firstMatchId() + (position - 1L) / 2);

                Optional<ParticipantId> participant1 =
                        firstRound
                                ? Optional.of(shuffledParticipants.get((position - 1) * 2).id())
                                : Optional.empty();
                Optional<ParticipantId> participant2 =
                        firstRound
                                ? Optional.of(shuffledParticipants.get((position - 1) * 2 + 1).id())
                                : Optional.empty();

                matches.add(new Match(
                        matchId,
                        tournamentId,
                        roundIndex + 1,
                        position,
                        participant1,
                        participant2,
                        Optional.empty(),
                        nextMatch
                ));
            }
        }
        return List.copyOf(matches);
    }

    private record RoundPlan(int matchCount, long firstMatchId) {
    }

    public enum DrawOutcome {
        GENERATED,
        ALREADY_EXISTS,
        NOT_FOUND,
        NOT_READY
    }
}
