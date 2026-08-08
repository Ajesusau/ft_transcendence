package com.transcendence.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@CrossOrigin(origins = "*")

public class PrintSaludos {
    @GetMapping("/api/hola")
    public String hola() {
        return "¡Hola Jefe de Equipo! El backend en Spring Boot está funcionando perfectamente.";
    }
    @GetMapping("/api/adios")
    public String adios() {
        return "Adios, no entiendo un carajo como funciona esto";
    }
}
