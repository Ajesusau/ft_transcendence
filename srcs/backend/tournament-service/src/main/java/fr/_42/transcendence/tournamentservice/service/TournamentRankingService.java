package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.Position;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TournamentRankingService {

    private final PositionRepository positionRepository;

    public TournamentRankingService(PositionRepository positionRepository) {
        this.positionRepository = Objects.requireNonNull(positionRepository);
    }

    public List<Position> getRanking(long tournamentId, List<InscriptionUsers> participants) {
        Map<Long, Integer> registrationOrder = new HashMap<>();
        for (int index = 0; index < participants.size(); index++) {
            registrationOrder.putIfAbsent(participants.get(index).getUserId(), index);
        }

        Comparator<Position> rankingOrder = Comparator
                .comparingInt(Position::getPoints)
                .reversed()
                .thenComparingInt(Position::getIndexPlace)
                .thenComparingInt(position -> registrationOrder.getOrDefault(
                        position.getUserId(),
                        Integer.MAX_VALUE
                ))
                .thenComparing(position -> String.valueOf(position.getUserId()));

        List<Position> ranking = new ArrayList<>(positionRepository.findByTournament_Id(tournamentId));
        ranking.sort(rankingOrder);
        return List.copyOf(ranking);
    }
}
