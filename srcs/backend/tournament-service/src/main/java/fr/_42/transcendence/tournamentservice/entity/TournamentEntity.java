package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "TOURNAMENT")
public class TournamentEntity {

    @Id
    private long id;

    private String name;

    private String description;

    private String location;

    @Column(name = "creation_event_time")
    private Instant creationTime;

    @Column(name = "init_event_time")
    private Instant initTime;

    @Column(name = "inscription_event_final_time")
    private Instant inscriptionFinalTime;

    private int capacity;

    protected TournamentEntity() {
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public Instant getCreationTime() {
        return creationTime;
    }

    public Instant getInitTime() {
        return initTime;
    }

    public Instant getInscriptionFinalTime() {
        return inscriptionFinalTime;
    }

    public int getCapacity() {
        return capacity;
    }
}
