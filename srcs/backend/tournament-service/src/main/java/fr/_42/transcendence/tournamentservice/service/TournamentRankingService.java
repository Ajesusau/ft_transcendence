package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.PositionEntity;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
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

    private final InscriptionRepository inscriptionRepository;
    private final PositionRepository positionRepository;
    private final InscriptionUsersRepository inscriptionUsersRepository;

    public TournamentRankingService(
            InscriptionRepository inscriptionRepository,
            PositionRepository positionRepository,
            InscriptionUsersRepository inscriptionUsersRepository
    ) {
        this.inscriptionRepository = Objects.requireNonNull(inscriptionRepository);
        this.positionRepository = Objects.requireNonNull(positionRepository);
        this.inscriptionUsersRepository = Objects.requireNonNull(inscriptionUsersRepository);
    }

    public Optional<List<PositionEntity>> getRanking(long tournamentId) {
        if (!inscriptionRepository.existsById(tournamentId)) {
            return Optional.empty();
        }

        List<InscriptionUsers> participants = inscriptionUsersRepository.findByTournamentId(tournamentId);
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
        return Optional.of(List.copyOf(ranking));
    }
}
