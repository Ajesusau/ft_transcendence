package fr._42.transcendence.tournamentservice.exception;

public class TournamentNotFoundException extends RuntimeException
{
	public TournamentNotFoundException(String message) {
		super(message);
	}
}
