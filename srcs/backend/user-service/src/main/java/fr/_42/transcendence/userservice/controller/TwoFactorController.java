package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.TwoFactorRequest;
import fr._42.transcendence.userservice.service.TwoFactorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        Long userId = Long.parseLong(principal.getName());
        String qrImageUri = twoFactorService.fac2Generator(userId);
        return ResponseEntity.ok(Map.of("QrUri", qrImageUri));
    }

    @PostMapping("/enable")
    public ResponseEntity<?> fac2Enable (Principal principal,@Valid @RequestBody TwoFactorRequest twoFactorRequest){
        Long userId = Long.parseLong(principal.getName());
        twoFactorService.fac2Enable(userId, twoFactorRequest.code());
        return ResponseEntity.ok(Map.of("mensaje", "2fa activado correctamente"));
    }

    @PostMapping("/disable")
    public ResponseEntity<?> fac2Disable (Principal principal,@Valid  @RequestBody TwoFactorRequest twoFactorRequest){
        Long userId = Long.parseLong(principal.getName());
        twoFactorService.fac2Disable(userId, twoFactorRequest.code());
        return ResponseEntity.ok(Map.of("mensaje", "2fa desactivado correctamente"));
    }

}
