package fr._42.transcendence.websocketsservice.listener;

import java.security.Principal;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import fr._42.transcendence.websocketsservice.service.PresenceService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PresenceEventListener
{
	private final PresenceService presenceService;

	@EventListener(ApplicationReadyEvent.class)
	public void onStartup()
	{
		presenceService.clearAll();
	}

	@EventListener
	public void onConnected(SessionConnectedEvent event)
	{
		Principal user = event.getUser();

		if (user == null)
			return ;

		String sessionId = StompHeaderAccessor.wrap(event.getMessage()).getSessionId();
		presenceService.userConnected(user.getName(), sessionId);
	}

	@EventListener
	public void onDisconnected(SessionDisconnectEvent event)
	{
		Principal user = event.getUser();

		if (user == null)
			return ;

		presenceService.userDissconnected(user.getName(), event.getSessionId());
	}
}
