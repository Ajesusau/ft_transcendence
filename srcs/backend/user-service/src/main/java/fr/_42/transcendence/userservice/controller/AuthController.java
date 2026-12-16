package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.*;
import fr._42.transcendence.userservice.service.AuthService;
import fr._42.transcendence.userservice.service.OAuth42Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/user/auth")
class AuthController {
    @Value("${app.appUrl}")
    private String appUrl;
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
    public ResponseEntity<?> userVerify2fa(Principal principal,@Valid  @RequestBody TwoFactorRequest request){
        Long userId = Long.parseLong(principal.getName());
        LoginResponse response = authService.loginVerify2fa(userId, request.code());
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
    public ResponseEntity<?> callback42(@RequestParam("code") String code) {
        String ticket = oAuth42Service.login42(code);
        URI redirect = URI.create(appUrl + "/oauth/callback?ticket=" + ticket);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(redirect)
                .build();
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
}