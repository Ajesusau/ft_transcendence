package fr._42.transcendence.tournamentservice.dto;


/**
 *  Event that social service publishes to redis (channel "tournaments")
 *  when a tournament is created, updated or deleted.
 *
 *  @param type			"CREATE", "UPDATE" or "DELETE"
 *  @param tournament	tournament data, null when type is "Deleted"
 */
public record InscriptionWebsocketEvent(
				String			type,
				InscriptionDto	tournament
		) {}
