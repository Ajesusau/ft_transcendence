package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.UserDTO;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.IncompleteProfileException;
import fr._42.transcendence.userservice.exception.Intra42UnavailableException;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OAuth42Service {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final AuthService authService;
    private final RestClient restClient;
    private final UserService userService;
    private final RedisTemplate<Object, Object> redisTemplate;

    public OAuth42Service(@Value("${oAuth42.client-id}")  String clientId,
                          @Value("${oAuth42.client-secret}")  String clientSecret,
                          @Value("${oAuth42.redirect-uri}")  String redirectUri,
                          AuthService authService, UserService userService, RedisTemplate<Object, Object> redisTemplate) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.authService = authService;
        this.redisTemplate = redisTemplate;
        this.restClient = RestClient.create();
        this.userService = userService;
    }


    public String generateState() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        redisTemplate.opsForValue().set("oauth_state:" + state, "1", 5, TimeUnit.MINUTES);
        return state;
    }

    public void validateAndConsumeState(String state, String cookieState) {
        if (state == null || state.isBlank() || cookieState == null || cookieState.isBlank()) {
            throw new InvalidCredentialsException("Invalid OAuth state");
        }
        boolean matches = MessageDigest.isEqual(
                state.getBytes(StandardCharsets.UTF_8),
                cookieState.getBytes(StandardCharsets.UTF_8)
        );
        if (!matches || !Boolean.TRUE.equals(redisTemplate.delete("oauth_state:" + state))) {
            throw new InvalidCredentialsException("Invalid or expired OAuth state");
        }
    }

    public String login42(String code){
        if (code == null || code.isBlank()) {
            throw new InvalidCredentialsException("Invalid OAuth code");
        }
        String accessToken;
        Map<String, Object> userData;
        try {
            accessToken = request42Token(code);
            userData = request42UserData(accessToken);
        } catch (RestClientException e){
            throw new Intra42UnavailableException("Failed to authenticate with 42");
        }
        if (!(userData.get("id") instanceof Number idNumber)) {
            throw new IncompleteProfileException("Incomplete 42 profile");
        }
        Long intra42Id = idNumber.longValue();

        User user = userService.findByIntra42Id(intra42Id);
        if (user == null) {
            user = register42user(userData, intra42Id, accessToken);
        }

        String precode = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set("oauth:" + precode, String.valueOf(user.getId()), 30, TimeUnit.SECONDS);
        return precode;
    }

    public LoginResponse exchange42oauthcode(String ticket){
        Object value = redisTemplate.opsForValue().getAndDelete("oauth:" + ticket);
        if(value == null)
            throw new InvalidCredentialsException("Invalid token");
        String userId = value.toString();
        User user = userService.findById(Long.parseLong(userId));
        return authService.loginUser(user);
    }

    public User register42user(Map<String, Object> userData, Long intra42Id, String accessToken){
        String email = (String) userData.get("email");
        String username = (String) userData.get("login");

        if(email == null || email.isBlank() || username == null || username.isBlank()){
            throw new IncompleteProfileException("Incomplete 42 profile");
        }
        if (userService.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email is already registered");
        }

        username = generateUsernameAvailable(username);

        String name = (String) userData.get("usual_full_name");
        if (name == null || name.isBlank()) {
            name = username;
        }

        UserDTO userDTO = new UserDTO(
                name,
                email,
                username,
                null,
                null,
                intra42Id
        );
        User user = userService.addUser(userDTO);

        String avatarUrl = null;
        if (userData.get("image") instanceof Map<?, ?> imageMap) {
            if (imageMap.get("versions") instanceof Map<?, ?> versionsMap) {
                if (versionsMap.get("micro") instanceof String url) {
                    avatarUrl = url;
                }
            }
        }
        if (avatarUrl != null && avatarUrl.startsWith("https://cdn.intra.42.fr/")) {
            try {
                ResponseEntity<byte[]> response = restClient.get()
                        .uri(avatarUrl)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .toEntity(byte[].class);

                byte[] bytes = response.getBody();
                MediaType contentType = response.getHeaders().getContentType();
                if (bytes != null && bytes.length > 0 && bytes.length <= 10 * 1024 * 1024 && contentType != null) {
                    String mimeType = (contentType.getType() + "/" + contentType.getSubtype()).toLowerCase();
                    String extension = switch (mimeType) {
                        case "image/jpeg" -> ".jpg";
                        case "image/png" -> ".png";
                        case "image/webp" -> ".webp";
                        default -> null;
                    };
                    if (extension != null) {
                        userService.storeAvatar(user.getId(), bytes, extension);
                    }
                }
            } catch (Exception e) {
            }
        }
        return user;
    }

    private Map<String, Object> request42UserData(String accessToken){
        Map<String, Object> userData = restClient.get()
                .uri("https://api.intra.42.fr/v2/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(Map.class);

        if (userData == null || userData.isEmpty()) {
            throw new Intra42UnavailableException("Failed to authenticate with 42");
        }
        return userData;
    }

    private String generateUsernameAvailable(String username){
        String generatedUsername = username;
        while (userService.existsByUsername(generatedUsername)){
            String suffix = UUID.randomUUID().toString().substring(0, 4);
            generatedUsername = username + "_" + suffix;
        }
        return generatedUsername;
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

        if (response == null) {
            throw new Intra42UnavailableException("Failed to authenticate with 42");
        }

        String accessToken = (String) response.get("access_token");
        if (accessToken == null || accessToken.isBlank()) {
            throw new Intra42UnavailableException("Failed to authenticate with 42");
        }
        return accessToken;
    }
}
