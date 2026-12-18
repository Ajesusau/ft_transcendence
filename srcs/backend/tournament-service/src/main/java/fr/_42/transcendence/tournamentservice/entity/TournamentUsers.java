package fr._42.transcendence.tournamentservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tournament_users",
		uniqueConstraints = @UniqueConstraint(
			name = "uk_tournament_user",
			columnNames = {"tournament_id", "user_id"}
		)
	)
public class TournamentUsers
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long	id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tournament_id", nullable = false)
	private Tournament	tournament;

	@Column(name = "user_id", nullable = false)
	private Long	userId;
}
