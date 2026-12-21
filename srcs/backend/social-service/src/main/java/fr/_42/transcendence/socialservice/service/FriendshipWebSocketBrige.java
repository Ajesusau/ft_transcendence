package fr._42.transcendence.socialservice.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr._42.transcendence.socialservice.dto.FriendshipEvent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FriendshipWebSocketBrige 
{

	private final StringRedisTemplate	redis;
	private final ObjectMapper			objectMapper;

	@TransactionalEventListener(fallbackExecution = true)
	public void onFriendshipEvent(FriendshipEvent event) {
		try {
			String json = objectMapper.writeValueAsString(event);
			redis.convertAndSend("friendships", json);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
	}
}
