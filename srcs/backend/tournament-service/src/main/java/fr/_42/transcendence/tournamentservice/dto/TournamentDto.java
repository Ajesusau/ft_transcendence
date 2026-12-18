package fr._42.transcendence.tournamentservice.dto;

import java.time.Instant;

public record TournamentDto(
		Long	id,
		String	name,
		String	description,
		Instant	inscriptionEventTime,
		Instant	initEventTime,
		int		capacity,
		int		maxCapacity
		) {
}
