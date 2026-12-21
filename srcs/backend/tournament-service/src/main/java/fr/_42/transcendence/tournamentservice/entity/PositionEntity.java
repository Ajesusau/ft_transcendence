package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "position",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_position_tournament_user",
                columnNames = {"tournament_id", "user_id"}
        )
)
public class PositionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Inscription tournament;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "index_place")
    private Integer indexPlace;

    private Integer points;

    @Column(name = "points_entered", nullable = false, columnDefinition = "boolean not null default false")
    private boolean pointsEntered;

    @Column(name = "points_round")
    private Integer pointsRound;

    public void updatePlacementAndPoints(Integer indexPlace, Integer points, boolean pointsEntered, Integer pointsRound) {
        this.indexPlace = indexPlace;
        this.points = points;
        this.pointsEntered = pointsEntered;
        this.pointsRound = pointsRound;
    }
}
