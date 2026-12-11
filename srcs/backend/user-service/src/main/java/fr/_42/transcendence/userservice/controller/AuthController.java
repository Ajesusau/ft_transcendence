package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.LoginRequest;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.dto.TwoFactorRequest;
import fr._42.transcendence.userservice.service.AuthService;
import fr._42.transcendence.userservice.service.OAuth42Service;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/user/auth")
class AuthController {

    private final AuthService authService;
    private final OAuth42Service oAuth42Service;

    public AuthController(AuthService authService, OAuth42Service oAuth42Service){
        this.authService = authService;
        this.oAuth42Service = oAuth42Service;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest){
        authService.registerUser(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Registrado correctamente"
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@Valid @RequestBody LoginRequest loginRequest){
        LoginResponse loguinResponse = authService.checkCredentials(loginRequest.email(), loginRequest.password());
        return ResponseEntity.ok(loguinResponse);
    }

    @PostMapping("/verify-2fa")
    public ResponseEntity<?> userVerify2fa(Principal principal,@Valid  @RequestBody TwoFactorRequest twoFactorRequest){
        Long userId = Long.parseLong(principal.getName());
        LoginResponse loguinResponse = authService.loginVerify2fa(userId, twoFactorRequest.code());
        return ResponseEntity.ok(loguinResponse);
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
        LoginResponse loguinResponse = oAuth42Service.login42(code);
        return ResponseEntity.ok(loguinResponse);
    }
}