package fr._42.transcendence.socialservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Tournament
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Tournament")
public class Tournament
{
	public static final int MAX_CAPACITY=16;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@OneToMany(mappedBy = "tournament", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TournamentUsers> participants = new ArrayList<>();

	@NotBlank 
	private String	name;
	
	@NotBlank
	private String	Description;
	
	@NotBlank
	private String	Modal;

	@NotNull
	private Instant	CreationEventTime;

	@NotNull
	@FutureOrPresent
	private Instant	InscriptionEventFinalTime;

	@NotNull
	@FutureOrPresent
	private Instant	InitEventTime;

	private int	capacity;
}
