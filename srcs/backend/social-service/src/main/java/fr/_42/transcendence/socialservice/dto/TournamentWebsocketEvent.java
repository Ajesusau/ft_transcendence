package fr._42.transcendence.socialservice.dto;


/**
 *  Event that social service publishes to redis (channel "tournaments")
 *  when a tournament is created, updated or deleted.
 *
 *  @param type			"CREATED", "UPDATED" or "DELETED"
 *  @param tournament	tournament data, null when type is "Deleted"
 */
public record TournamentWebsocketEvent(
				String			type,
				TournamentDto	tournament
		) {}
