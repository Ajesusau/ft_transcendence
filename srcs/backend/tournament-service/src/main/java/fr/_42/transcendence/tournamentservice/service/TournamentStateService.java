package fr._42.transcendence.tournamentservice.service;

import fr._42.transcendence.tournamentservice.domain.Tournament;
import fr._42.transcendence.tournamentservice.repository.ParticipantRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Service
public class TournamentStateService {

    private final TournamentRepository tournamentRepository;
    private final ParticipantRepository participantRepository;

    public TournamentStateService(
            TournamentRepository tournamentRepository,
            ParticipantRepository participantRepository
    ) {
        this.tournamentRepository = tournamentRepository;
        this.participantRepository = participantRepository;
    }

    public Optional<TournamentStateView> getState(long tournamentId, Instant now) {
        Objects.requireNonNull(now, "El instante actual es obligatorio");
        Optional<Tournament> tournamentResult = tournamentRepository.findById(tournamentId);
        if (tournamentResult.isEmpty()) {
            return Optional.empty();
        }
        Tournament tournament = tournamentResult.orElseThrow();

        int enrolledParticipants = participantRepository.findByTournamentId(tournamentId).size();
        if (enrolledParticipants > tournament.capacity()) {
            throw new IllegalStateException("El número de inscritos supera la capacidad del torneo");
        }

        boolean started = !now.isBefore(tournament.initTime());
        boolean beforeCreation = now.isBefore(tournament.creationTime());
        boolean registrationOpen = !beforeCreation
                && now.isBefore(tournament.inscriptionFinalTime())
                && !started
                && enrolledParticipants < tournament.capacity();
        boolean readyForDraw = !now.isBefore(tournament.inscriptionFinalTime())
                && !started
                && enrolledParticipants == tournament.capacity();

        TournamentStatus status;
        if (started) {
            status = !now.isBefore(tournament.inscriptionFinalTime())
                    && enrolledParticipants < tournament.capacity()
                    ? TournamentStatus.CANCELLED
                    : TournamentStatus.STARTED;
        } else if (beforeCreation) {
            status = TournamentStatus.NOT_OPEN_YET;
        } else if (readyForDraw) {
            status = TournamentStatus.READY_FOR_DRAW;
        } else if (!now.isBefore(tournament.inscriptionFinalTime())) {
            status = TournamentStatus.CANCELLED;
        } else if (enrolledParticipants == tournament.capacity()) {
            status = TournamentStatus.FULL;
        } else {
            status = TournamentStatus.OPEN;
        }

        return Optional.of(new TournamentStateView(
                enrolledParticipants,
                tournament.capacity(),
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
