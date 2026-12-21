package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.MatchEntity;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

@Service
public class TournamentDrawService {

    private final TournamentStateService tournamentStateService;
    private final InscriptionRepository inscriptionRepository;
    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final MatchRepository matchRepository;

    public TournamentDrawService(
            TournamentStateService tournamentStateService,
            InscriptionRepository inscriptionRepository,
            InscriptionUsersRepository inscriptionUsersRepository,
            MatchRepository matchRepository
    ) {
        this.tournamentStateService = tournamentStateService;
        this.inscriptionRepository = inscriptionRepository;
        this.inscriptionUsersRepository = inscriptionUsersRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional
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
        if (matchRepository.existsByTournament_Id(tournamentId)) {
            return DrawOutcome.ALREADY_EXISTS;
        }

        List<Long> participants = inscriptionUsersRepository.findByTournamentId(tournamentId).stream()
                .map(InscriptionUsers::getUserId)
                .sorted()
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        if (participants.size() != state.capacity()) {
            throw new IllegalStateException("El número de inscritos cambió durante la preparación del sorteo");
        }
        if (new HashSet<>(participants).size() != participants.size()) {
            throw new IllegalStateException("El torneo contiene identificadores de participante duplicados");
        }

        Collections.shuffle(participants, random);
        saveBracket(tournamentId, state.capacity(), participants);
        return DrawOutcome.GENERATED;
    }

    // Se guarda de la última ronda a la primera para conocer el ID real del siguiente partido
    private void saveBracket(long tournamentId, int capacity, List<Long> shuffledParticipants) {
        Inscription tournament = inscriptionRepository.getReferenceById(tournamentId);
        List<Integer> matchCounts = new ArrayList<>();
        for (int count = capacity / 2; count > 0; count /= 2) {
            matchCounts.add(count);
        }

        List<MatchEntity> nextRound = List.of();
        for (int roundIndex = matchCounts.size() - 1; roundIndex >= 0; roundIndex--) {
            boolean firstRound = roundIndex == 0;
            List<MatchEntity> currentRound = new ArrayList<>();
            for (int position = 1; position <= matchCounts.get(roundIndex); position++) {
                MatchEntity match = new MatchEntity();
                match.setTournament(tournament);
                match.setRoundNumber(roundIndex + 1);
                match.setPositionInRound(position);
                if (firstRound) {
                    match.setParticipantA(shuffledParticipants.get((position - 1) * 2));
                    match.setParticipantB(shuffledParticipants.get((position - 1) * 2 + 1));
                }
                if (!nextRound.isEmpty()) {
                    match.setNextMatchId(nextRound.get((position - 1) / 2).getId());
                }
                currentRound.add(matchRepository.save(match));
            }
            nextRound = currentRound;
        }
    }

    public enum DrawOutcome {
        GENERATED,
        ALREADY_EXISTS,
        NOT_FOUND,
        NOT_READY
    }
}
