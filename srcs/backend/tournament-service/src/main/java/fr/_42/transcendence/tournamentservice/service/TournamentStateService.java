package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import fr._42.transcendence.tournamentservice.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Service
public class TournamentStateService {

    private final InscriptionRepository inscriptionRepository;
    private final InscriptionUsersRepository inscriptionUsersRepository;
    private final MatchRepository matchRepository;

    public TournamentStateService(
            InscriptionRepository inscriptionRepository,
            InscriptionUsersRepository inscriptionUsersRepository,
            MatchRepository matchRepository
    ) {
        this.inscriptionRepository = inscriptionRepository;
        this.inscriptionUsersRepository = inscriptionUsersRepository;
        this.matchRepository = matchRepository;
    }

    public Optional<TournamentStateView> getState(long tournamentId, Instant now) {
        Objects.requireNonNull(now, "The current instant is required");
        Optional<Inscription> tournamentResult = inscriptionRepository.findById(tournamentId);
        if (tournamentResult.isEmpty()) {
            return Optional.empty();
        }
        Inscription tournament = tournamentResult.orElseThrow();
        int capacity = Inscription.MAX_CAPACITY;

        boolean hasBracket = matchRepository.existsByTournament_Id(tournamentId);
        int enrolledParticipants = hasBracket
                ? capacity
                : inscriptionUsersRepository.findByTournamentId(tournamentId).size();
        if (enrolledParticipants > capacity) {
            throw new IllegalStateException("The number of enrolled users exceeds the tournament capacity");
        }

        boolean started = !now.isBefore(tournament.getInitEventTime());
        boolean beforeCreation = now.isBefore(tournament.getCreationEventTime());
        boolean registrationOpen = !beforeCreation
                && now.isBefore(tournament.getInscriptionEventFinalTime())
                && !started
                && enrolledParticipants < capacity;
        boolean readyForDraw = !now.isBefore(tournament.getInscriptionEventFinalTime())
                && enrolledParticipants == capacity;

        TournamentStatus status;
        if (started) {
            status = !now.isBefore(tournament.getInscriptionEventFinalTime())
                    && enrolledParticipants < capacity
                    ? TournamentStatus.CANCELLED
                    : TournamentStatus.STARTED;
        } else if (beforeCreation) {
            status = TournamentStatus.NOT_OPEN_YET;
        } else if (readyForDraw) {
            status = TournamentStatus.READY_FOR_DRAW;
        } else if (!now.isBefore(tournament.getInscriptionEventFinalTime())) {
            status = TournamentStatus.CANCELLED;
        } else if (enrolledParticipants == capacity) {
            status = TournamentStatus.FULL;
        } else {
            status = TournamentStatus.OPEN;
        }

        return Optional.of(new TournamentStateView(
                enrolledParticipants,
                capacity,
                registrationOpen,
                readyForDraw,
                status
        ));
    }

    public enum TournamentStatus {
        NOT_OPEN_YET,
        OPEN,
        FULL,
        READY_FOR_DRAW,
        CANCELLED,
        STARTED
    }

    public record TournamentStateView(
            int enrolledParticipants,
            int capacity,
            boolean registrationOpen,
            boolean readyForDraw,
            TournamentStatus status
    ) {
    }
}
