package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OAuth42Service {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final RestClient restClient;

    public OAuth42Service(@Value("${oAuth42.client-id}")  String clientId,
                          @Value("${oAuth42.client-secret}")  String clientSecret,
                          @Value("${oAuth42.redirect-uri}")  String redirectUri,
                          UserRepository userRepository,
                          AuthService authService) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.userRepository = userRepository;
        this.authService = authService;
        this.restClient = RestClient.create();
    }


    public Map<String, Object> login42(String code){
        String accessToken = request42Token(code);
        Map<String, Object> userData = request42UserData(accessToken);
        return userData;
        //return new LoginResponse("COMPLETED", token, "Logueado correctamente");
    }
    private Map<String, Object> request42UserData(String accessToken){
        return restClient.get()
                .uri("https://api.intra.42.fr/v2/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(Map.class);
    }

    private String request42Token(String code) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        Map response = restClient.post()
                .uri("https://api.intra.42.fr/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(Map.class);

        return (String) response.get("access_token");
    }
}
