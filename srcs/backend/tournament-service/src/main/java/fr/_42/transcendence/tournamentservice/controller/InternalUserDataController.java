package fr._42.transcendence.tournamentservice.controller;

import fr._42.transcendence.tournamentservice.dto.TournamentUserDataExportResponse;
import fr._42.transcendence.tournamentservice.service.InternalUserDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/users")
public class InternalUserDataController {

    private final InternalUserDataService internalUserDataService ;

    public InternalUserDataController(InternalUserDataService internalUserDataService) {
        this.internalUserDataService = internalUserDataService;
    }

    @GetMapping("/{userId}/export")
    public ResponseEntity<TournamentUserDataExportResponse> exportUserData(@PathVariable Long userId){
        return ResponseEntity.ok(internalUserDataService.exportUserData(userId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUserData(@PathVariable Long userId){
        internalUserDataService.deleteUserData(userId);
        return ResponseEntity.noContent().build();
    }
}
