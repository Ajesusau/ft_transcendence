package fr._42.transcendence.socialservice.dto;

public record FriendshipEvent(
		String	type,
		Long	requesterId,
		Long	addresseeId
		) {
}
