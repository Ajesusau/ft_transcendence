package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.Position;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@Service
public class TournamentPointsService {

    private final TournamentDrawService drawService;
    private final TournamentResultService resultService;
    private final PositionRepository positionRepository;
    private final ParticipantRepository participantRepository;

    public TournamentPointsService(
            TournamentDrawService drawService,
            TournamentResultService resultService,
            PositionRepository positionRepository,
            ParticipantRepository participantRepository
    ) {
        this.drawService = Objects.requireNonNull(drawService);
        this.resultService = Objects.requireNonNull(resultService);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.participantRepository = Objects.requireNonNull(participantRepository);
    }

    public TournamentDrawService.DrawOutcome drawAndInitialize(long tournamentId, Instant now, Random random) {
        TournamentDrawService.DrawOutcome outcome = drawService.drawIfReady(tournamentId, now, random);
        if (outcome == TournamentDrawService.DrawOutcome.GENERATED) {
            initializePositions(tournamentId);
        }
        return outcome;
    }

    @Transactional
    public TournamentResultService.Result registerResult(long tournamentId, long matchId) {
        return resultService.registerResult(tournamentId, matchId);
    }

    private void initializePositions(long tournamentId) {
        if (!positionRepository.findByTournamentId(tournamentId).isEmpty()) {
            return;
        }
        List<Participant> participants = participantRepository.findByTournamentId(tournamentId).stream()
                .sorted(Comparator.comparing(participant -> participant.id().value()))
                .toList();
        List<Position> positions = new ArrayList<>(participants.size());
        for (int index = 0; index < participants.size(); index++) {
            positions.add(new Position(
                    tournamentId * 100 + index + 1,
                    tournamentId,
                    participants.get(index).id(),
                    index + 1,
                    0
            ));
        }
        positionRepository.saveAll(positions);
    }
}
