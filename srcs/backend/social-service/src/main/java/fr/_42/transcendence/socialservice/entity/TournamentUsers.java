package fr._42.transcendence.socialservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
			columnNames = {"tournament_id", "user_email"}
		)
	)
public class TournamentUsers
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long	id;

	@NotBlank 
	private String	role;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tournament_id", nullable = false)
	private Tournament	tournament;

	@Column(name = "user_email", nullable = false)
	private String	userEmail;
}
