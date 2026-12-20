package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "position")
public class PositionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tournament_id")
    private Long tournament;

    @Column(name = "\"user\"")
    private String user;

    @Column(name = "index_place")
    private Integer indexPlace;

    private Integer points;

    @Column(name = "points_entered", nullable = false, columnDefinition = "boolean not null default false")
    private boolean pointsEntered;

    @Column(name = "points_round")
    private Integer pointsRound;

    protected PositionEntity() {
    }

    public PositionEntity(
            Long id,
            Long tournament,
            String user,
            Integer indexPlace,
            Integer points,
            boolean pointsEntered,
            Integer pointsRound
    ) {
        this.id = id;
        this.tournament = tournament;
        this.user = user;
        this.indexPlace = indexPlace;
        this.points = points;
        this.pointsEntered = pointsEntered;
        this.pointsRound = pointsRound;
    }

    public void updatePlacementAndPoints(Integer indexPlace, Integer points, boolean pointsEntered, Integer pointsRound) {
        this.indexPlace = indexPlace;
        this.points = points;
        this.pointsEntered = pointsEntered;
        this.pointsRound = pointsRound;
    }

    public boolean isPointsEntered() {
        return pointsEntered;
    }

    public Long getId() {
        return id;
    }

    public Long getTournament() {
        return tournament;
    }

    public String getUser() {
        return user;
    }

    public Integer getIndexPlace() {
        return indexPlace;
    }

    public Integer getPoints() {
        return points;
    }

    public Integer getPointsRound() {
        return pointsRound;
    }
}
