package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.*;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.service.AuthService;
import fr._42.transcendence.userservice.service.OAuth42Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/user/auth")
class AuthController {
    private static final String OAUTH42_STATE_COOKIE = "oauth42_state";
    private static final String OAUTH42_CALLBACK_PATH = "/user/auth/42/callback";

    @Value("${app.appUrl}")
    private String appUrl;
    @Value("${oAuth42.client-id}")
    private String clientId;
    @Value("${oAuth42.redirect-uri}")
    private String redirectUri;
    private final AuthService authService;
    private final OAuth42Service oAuth42Service;

    public AuthController(AuthService authService, OAuth42Service oAuth42Service){
        this.authService = authService;
        this.oAuth42Service = oAuth42Service;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request){
        authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Registrado correctamente"
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@Valid @RequestBody LoginRequest request){
        LoginResponse response = authService.checkCredentials(request.email(), request.password());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-2fa")
    public ResponseEntity<?> userVerify2fa(Principal principal, @RequestHeader("Authorization") String authHeader, @Valid @RequestBody TwoFactorRequest request){
        if (!authHeader.startsWith("Bearer "))
            throw new InvalidCredentialsException("Token invalido");
        Long userId = Long.parseLong(principal.getName());
        String token = authHeader.substring(7);
        LoginResponse response = authService.loginVerify2fa(userId, request.code(), token);
        return ResponseEntity.ok(response);
    }

    @PostMapping ("/logout")
    public ResponseEntity<?> userLogout(@RequestHeader(value = "Authorization", required = false) String authHeader){
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logoutUser(token);
        }
        return ResponseEntity.ok(Map.of("mensaje", "Sesión cerrada correctamente"));
    }

    @GetMapping("/42/callback")
    public ResponseEntity<?> callback42(
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "state", required = false) String state,
            @CookieValue(name = OAUTH42_STATE_COOKIE, required = false) String cookieState) {
        ResponseCookie clearCookie = buildStateCookie("", Duration.ZERO);
        try {
            oAuth42Service.validateAndConsumeState(state, cookieState);
            String ticket = oAuth42Service.login42(code);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                    .location(URI.create(appUrl + "/oauth/callback?ticket=" + ticket))
                    .build();
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                    .location(URI.create(appUrl + "/?error=email_exists"))
                    .build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                    .location(URI.create(appUrl + "/?error=oauth"))
                    .build();
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/42/exchange")
    public ResponseEntity<LoginResponse> exchange42oauthCode(@Valid @RequestBody OAuth42ExchangeRequest request){
        LoginResponse response = oAuth42Service.exchange42oauthcode(request.ticket());
        return ResponseEntity.ok(response);

    }

    @GetMapping("/42/login")
    public ResponseEntity<Void> login42() {
        String state = oAuth42Service.generateState();
        ResponseCookie stateCookie = buildStateCookie(state, Duration.ofMinutes(5));
        String url = "https://api.intra.42.fr/oauth/authorize"
                + "?client_id=" + clientId
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8)
                + "&response_type=code"
                + "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.SET_COOKIE, stateCookie.toString())
                .location(URI.create(url))
                .build();
    }

    private ResponseCookie buildStateCookie(String value, Duration maxAge) {
        return ResponseCookie.from(OAUTH42_STATE_COOKIE, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path(OAUTH42_CALLBACK_PATH)
                .maxAge(maxAge)
                .build();
    }
}