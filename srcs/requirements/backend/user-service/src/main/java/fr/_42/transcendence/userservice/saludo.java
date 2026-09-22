package fr._42.transcendence.userservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
class saludo {
    @GetMapping("/auth/hola")
    public String hola(){
        return "hola";
    }

}
