package fr._42.transcendence.tournamentservice.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record Tournament(
        long id,
        String name,
        String description,
        String location,
        Instant creationTime,
        Instant initTime,
        Instant inscriptionFinalTime,
        int capacity,
        List<Participant> participants
) {

    public Tournament {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del torneo no puede estar vacío");
        }
        Objects.requireNonNull(creationTime, "La fecha de creación es obligatoria");
        Objects.requireNonNull(initTime, "La fecha de inicio es obligatoria");
        Objects.requireNonNull(inscriptionFinalTime, "La fecha límite de inscripción es obligatoria");
        if (capacity < 2 || (capacity & (capacity - 1)) != 0) {
            throw new IllegalArgumentException("La capacidad debe ser una potencia de dos y al menos 2");
        }
        participants = List.copyOf(Objects.requireNonNull(participants, "La lista de participantes es obligatoria"));
    }
}
