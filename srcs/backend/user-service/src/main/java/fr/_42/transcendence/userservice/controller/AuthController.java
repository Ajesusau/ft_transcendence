package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.LoginRequest;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.dto.TwoFactorRequest;
import fr._42.transcendence.userservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/user/auth")
class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest){
        authService.registerUser(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Registrado correctamente"
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@RequestBody LoginRequest loginRequest){
        LoginResponse loguinResponse = authService.loginUser(loginRequest.email(), loginRequest.password());
        return ResponseEntity.ok(loguinResponse);
    }

    @PostMapping("/verify-2fa")
    public ResponseEntity<?> userVerify2fa(Principal principal, @RequestBody TwoFactorRequest twoFactorRequest){
        LoginResponse loguinResponse = authService.loginVerify2fa(principal.getName(), twoFactorRequest.code());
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
}
