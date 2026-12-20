package fr._42.transcendence.websocketsservice.controller;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import fr._42.transcendence.websocketsservice.service.PresenceService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PresenceController {

	private final PresenceService presenceService;
	
	@MessageMapping("/presence/activity")
	public void activity(Principal principal)
	{
		if (principal == null)
			return ;
		presenceService.registerActivity(principal.getName());
	}
}
