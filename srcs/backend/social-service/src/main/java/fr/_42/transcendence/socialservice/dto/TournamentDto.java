package fr._42.transcendence.socialservice.dto;

import java.time.*;

public record TournamentDto(
		Long	id,
		String	name,
		String	Description,
		String	Modal,
		Instant	InscriptionEventTime,
		Instant	InitEventTime,
		int		capacity
		) {
}
