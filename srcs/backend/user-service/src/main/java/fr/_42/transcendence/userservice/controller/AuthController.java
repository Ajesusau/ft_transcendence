package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.LoginRequest;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@RequestBody LoginRequest loginRequest){
        String jwToken = "test";
        LoginResponse loguinResponse = new LoginResponse("Logueado", jwToken);

        if (authService.checkLoginData(loginRequest.email(), loginRequest.password()))
            return ResponseEntity.ok(loguinResponse);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", "Credenciales incorrectas",
                "message", "El email o la contraseña no coinciden"
        ));
    }

    @PostMapping ("/logout/{id}")
    public String userLogout(@PathVariable Long id){
        if (authService.logoutUser(id))
            return "adios";
        return "usuario no encontrado";
    }
}