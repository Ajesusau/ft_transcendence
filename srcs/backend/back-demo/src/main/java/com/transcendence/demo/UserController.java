package com.transcendence.demo;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/bank/usuarios")
public class UserController {

    private final UserRepository userRepository;

    // Inyectamos el repositorio
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Recibe el JSON { "nombre": "Carlos" } desde el botón de React
    @PostMapping
    public String crearUsuario(@RequestBody Map<String, String> body) {
        String nombreRecibido = body.get("nombre");

        // 1. Crea el objeto usuario
        User usuario = new User(nombreRecibido);

        // 2. Lo guarda en PostgreSQL usando las credenciales traídas de Vault
        userRepository.save(usuario);

        // 3. Devuelve mensaje al Frontend
        return "¡Usuario '" + nombreRecibido + "' guardado correctamente en la Base de Datos!";
    }
}