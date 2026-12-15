package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Participant;
import fr._42.transcendence.tournamentservice.domain.ParticipantId;
import fr._42.transcendence.tournamentservice.domain.Position;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class TournamentRankingService {

    private final TournamentRepository tournamentRepository;
    private final PositionRepository positionRepository;
    private final ParticipantRepository participantRepository;

    public TournamentRankingService(
            TournamentRepository tournamentRepository,
            PositionRepository positionRepository,
            ParticipantRepository participantRepository
    ) {
        this.tournamentRepository = Objects.requireNonNull(tournamentRepository);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.participantRepository = Objects.requireNonNull(participantRepository);
    }

    public Optional<List<Position>> getRanking(long tournamentId) {
        if (tournamentRepository.findById(tournamentId).isEmpty()) {
            return Optional.empty();
        }

        List<Participant> participants = participantRepository.findByTournamentId(tournamentId);
        Map<ParticipantId, Integer> registrationOrder = new HashMap<>();
        for (int index = 0; index < participants.size(); index++) {
            registrationOrder.putIfAbsent(participants.get(index).id(), index);
        }

        Comparator<Position> rankingOrder = Comparator
                .comparingInt(Position::points)
                .reversed()
                .thenComparingInt(Position::indexPlace)
                .thenComparingInt(position -> registrationOrder.getOrDefault(
                        position.participantId(),
                        Integer.MAX_VALUE
                ))
                .thenComparing(position -> position.participantId().value());

        List<Position> ranking = new ArrayList<>(positionRepository.findByTournamentId(tournamentId));
        ranking.sort(rankingOrder);
        return Optional.of(List.copyOf(ranking));
    }
}
