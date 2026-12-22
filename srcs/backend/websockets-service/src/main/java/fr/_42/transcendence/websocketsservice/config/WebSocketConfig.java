package fr._42.transcendence.websocketsservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	@Value("${app.appUrl}")
	private String appUrl;
	private final JwtChannelInterceptor jwtChannelInterceptor;

	public WebSocketConfig(JwtChannelInterceptor jwtChannelInterceptor)
	{
		this.jwtChannelInterceptor = jwtChannelInterceptor;
	}

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry)
	{
		registry.addEndpoint("/ws")
				.setAllowedOriginPatterns(
						appUrl,
						"https://*.42malaga.com:*",
        		        "https://localhost:*",
            		    "https://127.0.0.1:*",
             			"https://trans.42.fr"
						);
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry)
	{
		registry.enableSimpleBroker("/topic", "/queue")
				.setHeartbeatValue(new long[]{10000, 10000})
				.setTaskScheduler(heartbeatScheduler());
		registry.setApplicationDestinationPrefixes("/app");
		registry.setUserDestinationPrefix("/user");
	}


	@Override
	public void configureClientInboundChannel(ChannelRegistration registration)
	{
		registration.interceptors(jwtChannelInterceptor);
	}

	@Bean
	public ThreadPoolTaskScheduler heartbeatScheduler()
	{
		ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
		scheduler.setPoolSize(1);
		scheduler.setThreadNamePrefix("ws-heatbeat-");
		scheduler.initialize();
		return scheduler;
	}
}
