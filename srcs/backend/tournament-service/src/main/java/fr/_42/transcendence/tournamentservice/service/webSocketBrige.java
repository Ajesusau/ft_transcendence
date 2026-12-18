package fr._42.transcendence.tournamentservice.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr._42.transcendence.tournamentservice.dto.InscriptionWebsocketEvent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class webSocketBrige {

	private final StringRedisTemplate	redis;
	private final ObjectMapper			objectMapper;

	@TransactionalEventListener(fallbackExecution =  true)
	public void TournamentInscription(InscriptionWebsocketEvent event)
	{
		try 
		{
			String json = objectMapper.writeValueAsString(event);
			redis.convertAndSend("tournaments", json);
		}
		catch (JsonProcessingException e)
		{
			e.printStackTrace();
		}
	}
}
