package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OAuth42Service {

    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private AuthService authService;
    private UserRepository userRepository;

    public OAuth42Service(@Value("${intra42.client-id}")  String clientId,
                          @Value("${intra42.client-secret}")  String clientSecret,
                          @Value("${intra42.redirect-uri}")  String redirectUri,
                          UserRepository userRepository,
                          AuthService authService) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.userRepository = userRepository;
        this.authService = authService;
    }
}
