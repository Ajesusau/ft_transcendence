package fr._42.transcendence.websocketsservice.config;

import fr._42.transcendence.websocketsservice.relay.ChatRelay;
import  fr._42.transcendence.websocketsservice.relay.TournamentRelay;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration 
public class RedisListenerConfig
{
	@Bean
	public RedisMessageListenerContainer redisListeners(RedisConnectionFactory connectionFactory, TournamentRelay tournamentRelay, ChatRelay chatRelay)
	{
		RedisMessageListenerContainer container = new RedisMessageListenerContainer();
		container.setConnectionFactory(connectionFactory);
		container.addMessageListener(tournamentRelay , new ChannelTopic("tournaments"));
		container.addMessageListener(chatRelay, new ChannelTopic("chat"));
		return container;
	}
}

