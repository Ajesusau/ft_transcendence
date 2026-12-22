package fr._42.transcendence.websocketsservice.config;

import java.util.List;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import fr._42.transcendence.websocketsservice.service.TokenBlacklistService;

@Component
public class JwtChannelInterceptor implements ChannelInterceptor
{
	private final JwtUtils jwtUtils;
	private final TokenBlacklistService blacklistService;

	public JwtChannelInterceptor(JwtUtils jwtUtils, TokenBlacklistService blacklistService)
	{
		this.jwtUtils = jwtUtils;
		this.blacklistService = blacklistService;
	}

	@Override
	public Message<?>	preSend(Message<?> message, MessageChannel channel)
	{
		StompHeaderAccessor accessor = MessageHeaderAccessor
			.getAccessor(message, StompHeaderAccessor.class);
		
		if (accessor == null)
			return message;

		if (StompCommand.CONNECT.equals(accessor.getCommand()))
		{
			String header = accessor.getFirstNativeHeader("Authorization");

			if (header == null || !header.startsWith("Bearer "))
				throw new MessagingException("Missing Token");

			String token = header.substring(7);

			if (blacklistService.isBlacklisted(token))
				throw new MessagingException("Token in blacklist");
			jwtUtils.validateJwtToken(token);
			String userId = jwtUtils.getUserIdFromJwtToken(token);
			String role = jwtUtils.getRoleFromJwtToken(token);
			long issuedAtMs = jwtUtils.getIssuedAtMsFromJwtToken(token);

			if (!"USER".equals(role) && !"ADMIN".equals(role))
				throw new MessagingException("Invalid role");

			if (blacklistService.isUserRevoked(userId, issuedAtMs))
				throw new MessagingException("Token revoked");

			accessor.setUser(
					new UsernamePasswordAuthenticationToken(userId,
															null,
															List.of(
																	new SimpleGrantedAuthority("ROLE_" + role)
																)
						)
					);
		}
		else if (StompCommand.DISCONNECT.equals(accessor.getCommand()))
			return message;
		else if(accessor.getUser() == null)
			throw new MessagingException("Not authenticated");
		else if (StompCommand.SEND.equals(accessor.getCommand())
				&& (accessor.getDestination() == null || !accessor.getDestination().startsWith("/app/")))
			throw new MessagingException("Forbidden destination");
		else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
				&& (accessor.getDestination() == null
					|| !List.of("/user/queue/messages", "/user/queue/friendships", "/topic/presence", "/topic/tournaments")
							.contains(accessor.getDestination())))
			throw new MessagingException("Forbidden destination");
		return message;
	}
}
