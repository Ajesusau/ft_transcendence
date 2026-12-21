package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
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

    public List<PositionEntity> getRanking(long tournamentId, List<InscriptionUsers> participants) {
        Map<Long, Integer> registrationOrder = new HashMap<>();
        for (int index = 0; index < participants.size(); index++) {
            registrationOrder.putIfAbsent(participants.get(index).getUserId(), index);
        }

        Comparator<PositionEntity> rankingOrder = Comparator
                .comparingInt(PositionEntity::getPoints)
                .reversed()
                .thenComparingInt(PositionEntity::getIndexPlace)
                .thenComparingInt(position -> registrationOrder.getOrDefault(
                        position.getUserId(),
                        Integer.MAX_VALUE
                ))
                .thenComparing(position -> String.valueOf(position.getUserId()));

        List<PositionEntity> ranking = new ArrayList<>(positionRepository.findByTournament_Id(tournamentId));
        ranking.sort(rankingOrder);
        return List.copyOf(ranking);
    }
}
