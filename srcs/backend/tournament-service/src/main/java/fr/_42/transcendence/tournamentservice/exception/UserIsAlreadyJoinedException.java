package fr._42.transcendence.tournamentservice.exception;

public class UserIsAlreadyJoinedException extends RuntimeException {

	public UserIsAlreadyJoinedException(String message) {
		super(message);
	}
}
