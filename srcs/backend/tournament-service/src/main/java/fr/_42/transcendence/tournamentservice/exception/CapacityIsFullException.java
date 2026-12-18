package fr._42.transcendence.tournamentservice.exception;

public class CapacityIsFullException extends  RuntimeException{

	public CapacityIsFullException(String message)
	{
		super(message);
	}
}
