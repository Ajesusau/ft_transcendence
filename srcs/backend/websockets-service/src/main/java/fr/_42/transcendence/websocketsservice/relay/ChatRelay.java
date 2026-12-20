package fr._42.transcendence.websocketsservice.relay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatRelay implements MessageListener
{
	private final SimpMessagingTemplate	messaging;
	private final ObjectMapper			objectMapper;

	@Override
	public void onMessage(Message message, byte[] pattern)
	{
		try {
			JsonNode event = objectMapper.readTree(message.getBody());
			String recipientId = event.get("recipientId").asText();
			String senderId = event.get("senderId").asText();

			messaging.convertAndSendToUser(recipientId, "/queue/messages", event);
			messaging.convertAndSendToUser(senderId, "/queue/messages", event);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
