package fr._42.transcendence.websocketsservice.listener;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fr._42.transcendence.websocketsservice.service.PresenceService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PresenceScheduler {

	private  final PresenceService presenceService;

	@Scheduled(fixedRate = 30_000)
	public void detectInactiveUsers()
	{
		presenceService.checkIfAFK();
	}
}
