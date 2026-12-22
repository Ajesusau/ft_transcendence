package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.dto.InscriptionDto;
import fr._42.transcendence.tournamentservice.dto.InscriptionWebsocketEvent;
import fr._42.transcendence.tournamentservice.dto.TournamentPositionExportDto;
import fr._42.transcendence.tournamentservice.dto.TournamentUserDataExportResponse;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.entity.Match;
import fr._42.transcendence.tournamentservice.entity.Position;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import fr._42.transcendence.tournamentservice.repository.PositionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InternalUserDataService {

    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final PositionRepository positionRepository;
    private final MatchRepository matchRepository;
    private final ApplicationEventPublisher events;

    public InternalUserDataService(InscriptionUsersRepository inscriptionUsersRepository,
                                   PositionRepository positionRepository,
                                   MatchRepository matchRepository,
                                   ApplicationEventPublisher events) {
        this.inscriptionUsersRepository = inscriptionUsersRepository;
        this.positionRepository = positionRepository;
        this.matchRepository = matchRepository;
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
        Instant now = Instant.now();
        List<InscriptionUsers> participations = inscriptionUsersRepository.findByUserId(userId);
        for (InscriptionUsers participation : participations) {
            Inscription tour = participation.getTournament();
            boolean closed = !now.isBefore(tour.getInscriptionEventFinalTime());
            boolean hasBracket = matchRepository.existsByTournament_Id(tour.getId());

            if (closed && hasBracket) {
                inscriptionUsersRepository.delete(participation);
                clearUserFromMatches(tour.getId(), userId);
            } else {
                int newCapacity = Math.max(0, tour.getCapacity() - 1);
                tour.setCapacity(newCapacity);
                inscriptionUsersRepository.delete(participation);
                events.publishEvent(new InscriptionWebsocketEvent("UPDATE", mapToDto(tour)));
            }
        }
        positionRepository.deleteByUserId(userId);
    }

    private void clearUserFromMatches(Long tournamentId, Long userId) {
        List<Match> matches = matchRepository
                .findWithLockByTournament_IdOrderByRoundNumberAscPositionInRoundAsc(tournamentId);
        Map<Long, Match> byId = matches.stream()
                .collect(Collectors.toMap(Match::getId, m -> m, (a, b) -> a));

        for (Match match : matches) {
            boolean isA = userId.equals(match.getParticipantA());
            boolean isB = userId.equals(match.getParticipantB());
            boolean isWinner = userId.equals(match.getWinner());
            if (!isA && !isB && !isWinner) {
                continue;
            }
            if (isA) {
                match.setParticipantA(null);
            }
            if (isB) {
                match.setParticipantB(null);
            }
            if (match.getWinner() == null) {
                Long opponent = isA ? match.getParticipantB() : match.getParticipantA();
                if (opponent != null) {
                    match.setWinner(opponent);
                    Match next = match.getNextMatchId() == null ? null : byId.get(match.getNextMatchId());
                    if (next != null && next.getWinner() == null) {
                        if (match.getPositionInRound() % 2 == 1) {
                            next.setParticipantA(opponent);
                        } else {
                            next.setParticipantB(opponent);
                        }
                    }
                } else {
                    boolean feedersClosed = matches.stream()
                            .filter(m -> match.getId().equals(m.getNextMatchId()))
                            .allMatch(m -> m.getWinner() != null);
                    if (feedersClosed) {
                        match.setWinner(0L);
                    }
                }
            } else if (isWinner) {
                match.setWinner(0L);
            }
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