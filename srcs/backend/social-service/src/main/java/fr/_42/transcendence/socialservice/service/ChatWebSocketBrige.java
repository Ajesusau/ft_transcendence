package fr._42.transcendence.socialservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ChatWebSocketBrige {

	private final StringRedisTemplate	redis;
	private final ObjectMapper			objectMapper;

	@TransactionalEventListener(fallbackExecution =  true)
	public void onChatMessage(ChatMessageResponse event) {
		try {
			String json = objectMapper.writeValueAsString(event);
			redis.convertAndSend("chat", json);
		} catch (JsonProcessingException e)	{
			e.printStackTrace();
		}
	}
}
