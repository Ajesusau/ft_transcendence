package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "tournament_users")
public class TournamentUserEntity {

    @Id
    private long id;

    @Column(name = "tournament_id")
    private long tournament;

    @Column(name = "user_id")
    private Long userId;

    protected TournamentUserEntity() {
    }

    public long getId() {
        return id;
    }

    public long getTournament() {
        return tournament;
    }

    public Long getUserId() {
        return userId;
    }
}
