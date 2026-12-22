package fr._42.transcendence.socialservice.controller;

import fr._42.transcendence.socialservice.dto.FriendResponse;
import fr._42.transcendence.socialservice.service.FriendshipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/friends")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @PostMapping("/request/{id}")
    public ResponseEntity<Void> sendRequest(Principal principal,
                                            @RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long id) {
        Long meId = Long.parseLong(principal.getName());
        friendshipService.sendRequest(meId, id, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/accept/{id}")
    public ResponseEntity<Void> acceptRequest(Principal principal, @PathVariable Long id) {
        Long meId = Long.parseLong(principal.getName());
        friendshipService.acceptRequest(meId, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<Void> rejectRequest(Principal principal, @PathVariable Long id) {
        Long meId = Long.parseLong(principal.getName());
        friendshipService.rejectRequest(meId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/request/{id}")
    public ResponseEntity<Void> cancelRequest(Principal principal, @PathVariable Long id) {
        Long meId = Long.parseLong(principal.getName());
        friendshipService.cancelRequest(meId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFriend(Principal principal, @PathVariable Long id) {
        Long meId = Long.parseLong(principal.getName());
        friendshipService.removeFriend(meId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/list")
    public ResponseEntity<List<FriendResponse>> listFriends(Principal principal) {
        Long meId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(friendshipService.listFriends(meId));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendResponse>> listRequests(Principal principal) {
        Long meId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(friendshipService.listIncomingRequests(meId));
    }

    @GetMapping("/requests/send")
    public ResponseEntity<List<FriendResponse>> listRequestSend(Principal principal) {
        Long meId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(friendshipService.listIncomingRequestsSend(meId));
    }
}