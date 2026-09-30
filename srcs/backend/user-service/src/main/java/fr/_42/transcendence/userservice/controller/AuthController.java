package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.LoginRequest;
import fr._42.transcendence.userservice.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public String userLogin(@RequestBody LoginRequest loginRequest){
        if (authService.checkLoginData(loginRequest.email(), loginRequest.password()))
            return "Logueado";
        return "No logueado";
    }

    @PostMapping ("/logout/{id}")
    public String userLogout(@PathVariable Long id){
        if (authService.logoutUser(id))
            return "adios";
        return "usuario no encontrado";
    }
}