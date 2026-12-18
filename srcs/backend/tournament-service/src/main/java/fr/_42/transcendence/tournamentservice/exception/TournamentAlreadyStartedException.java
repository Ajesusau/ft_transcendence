package fr._42.transcendence.tournamentservice.exception;

public class TournamentAlreadyStartedException extends RuntimeException {
	public TournamentAlreadyStartedException(String message)
	{
		super(message);
	}
}
