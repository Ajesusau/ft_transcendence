package fr._42.transcendence.websocketsservice.relay;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FriendShipRelay implements MessageListener
{
	private final SimpMessagingTemplate	messaging;
	private final ObjectMapper			objectMapper;

	@Override
	public void onMessage(Message message, byte[] pattern)
	{
		try
		{
			JsonNode event = objectMapper.readTree(message.getBody());
			String requesterId = event.get("requesterId").asText();
			String addresseeId = event.get("addresseeId").asText();

			messaging.convertAndSendToUser(requesterId, "/queue/friendships", event);
			messaging.convertAndSendToUser(addresseeId, "/queue/friendships", event);
		}
		catch (Exception ex)
		{
			ex.printStackTrace();
		}
	}
}

