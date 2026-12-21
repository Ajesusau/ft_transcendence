package fr._42.transcendence.websocketsservice.service;

import java.util.List;
import java.util.Set;

import jakarta.annotation.PostConstruct;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import fr._42.transcendence.websocketsservice.dto.PresenceEvent;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PresenceService
{
	public static final long INACTIVITY_MS = 5 * 60 * 1000L;

	private static final String					SESSIONS_KEY    = "presence:sessions:";
	private static final String					ACTIVITY_KEY    = "presence:activity:";
	private static final String					STATUS_KEY      = "presence:status:";
	private static final String					LASTSEEN_KEY    = "presence:lastseen:";
	private static final String					CONNECTED_USERS = "presence:connected-users";
	private static final String					TOPIC           = "/topic/presence";

	private final StringRedisTemplate			redis;
	private final SimpMessagingTemplate			messaging;

	public synchronized void userConnected(String userId, String sessionId)
	{
		redis.opsForSet().add(SESSIONS_KEY + userId, sessionId);
		redis.opsForSet().add(CONNECTED_USERS, userId);
		touch(userId);
		updateAndBroadcast(userId);
	}


	public synchronized void userDisconnected(String userId, String sessionId)
	{
		Long	removed = redis.opsForSet().remove(SESSIONS_KEY + userId, sessionId);
		if (removed == null || removed == 0) return ;
		Long	remaining = redis.opsForSet().size(SESSIONS_KEY + userId);
		if(remaining == null || remaining == 0)
		{
			redis.opsForSet().remove(CONNECTED_USERS, userId);
			redis.delete(ACTIVITY_KEY + userId);
			redis.opsForValue().set(LASTSEEN_KEY + userId, String.valueOf(System.currentTimeMillis()));
		}
		updateAndBroadcast(userId);
	}

	public  synchronized void registerActivity(String userId)
	{
		if (!Boolean.TRUE.equals(redis.opsForSet().isMember(CONNECTED_USERS, userId)))
			return ;
		touch(userId);
		updateAndBroadcast(userId);
	}

	public synchronized void checkIfAFK()
	{
		Set<String> users = redis.opsForSet().members(CONNECTED_USERS);
		if (users == null)
			return ;
		for (String userId : users)
			updateAndBroadcast(userId);
	}

	public PresenceEvent getPresence(String userId)
	{
		return new PresenceEvent(Long.valueOf(userId), computeStatus(userId), getLastSeen(userId));
	}

	@PostConstruct
	public void clearAll()
	{
		for (String prefix: List.of(SESSIONS_KEY, ACTIVITY_KEY, STATUS_KEY))
		{
			Set<String> keys = redis.keys(prefix + "*");
			if (keys != null && !keys.isEmpty())
				redis.delete(keys);
		}
		redis.delete(CONNECTED_USERS);
	}
	
	private void touch(String userId)
	{
		redis.opsForValue().set(ACTIVITY_KEY + userId,
				String.valueOf(System.currentTimeMillis()));
	}

	private PresenceEvent.Status	computeStatus(String userId)
	{
		Long sessions = redis.opsForSet().size(SESSIONS_KEY + userId);

		if (sessions == null || sessions == 0)
			return  PresenceEvent.Status.OFFLINE;

		String last = redis.opsForValue().get(ACTIVITY_KEY + userId);
		if (last == null)
			return  PresenceEvent.Status.AFK;

		Long idle = System.currentTimeMillis() - Long.parseLong(last);
		return idle > INACTIVITY_MS ? PresenceEvent.Status.AFK : PresenceEvent.Status.ONLINE;
	}
	
	private void updateAndBroadcast(String userId)
	{
		PresenceEvent.Status current = computeStatus(userId);
		
		String previous = redis.opsForValue().getAndSet(STATUS_KEY + userId, current.name());
		if (current.name().equals(previous))
			return;
		messaging.convertAndSend(TOPIC, new PresenceEvent(Long.valueOf(userId), current, getLastSeen(userId)));
	}

	private Long getLastSeen(String userId)
	{
		String value = redis.opsForValue().get(LASTSEEN_KEY + userId);
		return value == null ? null : Long.valueOf(value);
	}
}

