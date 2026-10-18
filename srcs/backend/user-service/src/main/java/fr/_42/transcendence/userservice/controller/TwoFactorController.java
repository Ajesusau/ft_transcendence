package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.service.TwoFactorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/user/2fa")
class TwoFactorController {

    private final TwoFactorService twoFactorService;

    public TwoFactorController (TwoFactorService twoFactorService){
        this.twoFactorService = twoFactorService;
    }

    @GetMapping ("/generate")
    public ResponseEntity<?> fac2Generator (Principal principal){
        String qrSecretUrl = twoFactorService.fac2Generator(principal.getName());
        return ResponseEntity.ok(Map.of("QrUrl", qrSecretUrl));
    }

}
