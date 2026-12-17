package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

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

    @Column(name = "tournament_id", nullable = false)
    private Long tournamentId;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

    @Column(name = "position_in_round", nullable = false)
    private Integer positionInRound;

    @Column(name = "participanta")
    private String participantA;

    @Column(name = "participantb")
    private String participantB;

    private String winner;

    @Column(name = "next_match_id")
    private Long nextMatchId;

    protected MatchEntity() {
    }

    public MatchEntity(
            Long tournamentId,
            Integer roundNumber,
            Integer positionInRound,
            String participantA,
            String participantB,
            String winner,
            Long nextMatchId
    ) {
        this.tournamentId = tournamentId;
        this.roundNumber = roundNumber;
        this.positionInRound = positionInRound;
        this.participantA = participantA;
        this.participantB = participantB;
        this.winner = winner;
        this.nextMatchId = nextMatchId;
    }

    public Long getId() {
        return id;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public Integer getRoundNumber() {
        return roundNumber;
    }

    public Integer getPositionInRound() {
        return positionInRound;
    }

    public String getParticipantA() {
        return participantA;
    }

    public String getParticipantB() {
        return participantB;
    }

    public String getWinner() {
        return winner;
    }

    public Long getNextMatchId() {
        return nextMatchId;
    }

    public void setParticipantA(String participantA) {
        this.participantA = participantA;
    }

    public void setParticipantB(String participantB) {
        this.participantB = participantB;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public void setNextMatchId(Long nextMatchId) {
        this.nextMatchId = nextMatchId;
    }
}
