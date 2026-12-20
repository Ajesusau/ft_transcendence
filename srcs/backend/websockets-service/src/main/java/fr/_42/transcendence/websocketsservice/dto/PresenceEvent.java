package fr._42.transcendence.websocketsservice.dto;


public record PresenceEvent(
	Long	userId,
	Status	status,
	Long	lastSeen

)
{

	public  enum Status {
		ONLINE,
		AFK,
		OFFLINE
	}
}
