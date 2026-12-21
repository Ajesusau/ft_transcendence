package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.dto.InscriptionDto;
import fr._42.transcendence.tournamentservice.dto.InscriptionWebsocketEvent;
import fr._42.transcendence.tournamentservice.dto.TournamentPositionExportDto;
import fr._42.transcendence.tournamentservice.dto.TournamentUserDataExportResponse;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.Position;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InternalUserDataService {

    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final PositionRepository positionRepository;
    private final ApplicationEventPublisher events;

    public InternalUserDataService(InscriptionUsersRepository inscriptionUsersRepository,
                                   PositionRepository positionRepository,
                                   ApplicationEventPublisher events) {
        this.inscriptionUsersRepository = inscriptionUsersRepository;
        this.positionRepository = positionRepository;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public TournamentUserDataExportResponse exportUserData(Long userId) {
        List<InscriptionDto> tournaments = inscriptionUsersRepository.findByUserId(userId)
                .stream()
                .map(InscriptionUsers::getTournament)
                .map(this::mapToDto)
                .toList();
        List<TournamentPositionExportDto> positions = positionRepository.findByUserId(userId)
                .stream()
                .map(this::mapPositionToDto)
                .toList();
        return new TournamentUserDataExportResponse(tournaments, positions);
    }

    @Transactional
    public void deleteUserData(Long userId) {
        List<InscriptionUsers> participations = inscriptionUsersRepository.findByUserId(userId);
        for (InscriptionUsers participation : participations) {
            Inscription tour = participation.getTournament();
            int newCapacity = Math.max(0, tour.getCapacity() - 1);
            tour.setCapacity(newCapacity);
            inscriptionUsersRepository.delete(participation);
            events.publishEvent(new InscriptionWebsocketEvent("UPDATE", mapToDto(tour)));
        }
    }

    private InscriptionDto mapToDto(Inscription tournament) {
        return new InscriptionDto(
                tournament.getId(),
                tournament.getName(),
                tournament.getDescription(),
                tournament.getLocation(),
                tournament.getInscriptionEventFinalTime(),
                tournament.getInitEventTime(),
                tournament.getCapacity(),
                Inscription.MAX_CAPACITY
        );
    }

    private TournamentPositionExportDto mapPositionToDto(Position position) {
        return new TournamentPositionExportDto(
                position.getTournament().getId(),
                position.getIndexPlace(),
                position.getPoints(),
                position.getPointsRound()
        );
    }
}