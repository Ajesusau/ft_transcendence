package fr._42.transcendence.websocketsservice.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr._42.transcendence.websocketsservice.dto.PresenceEvent;
import fr._42.transcendence.websocketsservice.exception.InvalidData;
import fr._42.transcendence.websocketsservice.service.PresenceService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/presence")
@RequiredArgsConstructor
public class PresenceRestController {

	private static final int MAX_IDS = 100;

	private final PresenceService presenceService;

	@GetMapping
	public ResponseEntity<List<PresenceEvent>> getPresence(@RequestParam List<Long> ids)
	{
		if (ids.size() > MAX_IDS)
			throw new InvalidData("too many ids(max" + MAX_IDS + ")");
		List<PresenceEvent> result = ids.stream()
										.distinct()
										.map(id -> presenceService.getPresence(String.valueOf(id)))
										.toList();
		return ResponseEntity.ok(result);
	}
}
