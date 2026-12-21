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
        name = "tournament_matches",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_match_slot",
                columnNames = {"tournament_id", "round_number", "position_in_round"}
        )
)
public class MatchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Inscription tournament;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

    @Column(name = "position_in_round", nullable = false)
    private Integer positionInRound;

    @Column(name = "participant_a")
    private Long participantA;

    @Column(name = "participant_b")
    private Long participantB;

    private Long winner;

    @Column(name = "next_match_id")
    private Long nextMatchId;
}
