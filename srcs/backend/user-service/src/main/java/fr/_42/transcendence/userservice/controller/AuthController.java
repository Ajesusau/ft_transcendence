package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.LoginRequest;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user/auth")
class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;

    public AuthController(AuthService authService, JwtUtils jwtUtils){
        this.authService = authService;
        this.jwtUtils = jwtUtils;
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
        String jwToken;
        LoginResponse loguinResponse;
        jwToken = jwtUtils.generateJwtToken(loginRequest.email());
        authService.loginUser(loginRequest.email(), loginRequest.password());
        loguinResponse = new LoginResponse("Logueado", jwToken);
        return ResponseEntity.ok(loguinResponse);
    }

    @PostMapping ("/logout/{id}")
    public ResponseEntity<?> userLogout(@PathVariable Long id){
        authService.logoutUser(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "adios"
        ));
    }
}