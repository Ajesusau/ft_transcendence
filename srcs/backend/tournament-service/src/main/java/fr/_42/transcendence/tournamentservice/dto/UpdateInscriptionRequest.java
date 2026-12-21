package fr._42.transcendence.tournamentservice.dto;

import java.time.Instant;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateInscriptionRequest(
		@NotBlank @Size(max = 50)	String	name,
		@NotBlank @Size(max = 250)	String	description,
		@NotBlank @Size(max = 100)				String	location,
		@NotNull @Future 			Instant	initEventTime,
		@NotNull @Future			Instant	inscriptionEventTime
		)
{
	@AssertTrue(message = "Inscription must end before tournament stars")
	public boolean isbefore()
	{
		if (inscriptionEventTime == null || initEventTime == null)
			return true;
		return inscriptionEventTime.isBefore(initEventTime());
	}
}
