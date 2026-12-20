package fr._42.transcendence.socialservice.controller;

import fr._42.transcendence.socialservice.dto.ChatConversationResponse;
import fr._42.transcendence.socialservice.dto.ChatMessageRequest;
import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import fr._42.transcendence.socialservice.service.ChatMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatMessageController {

    private final ChatMessageService chatMessageService;


    public ChatMessageController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ChatConversationResponse>> getConversations(Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(chatMessageService.getConversations(userId));
    }

    @GetMapping("/messages/{otherId}")
    ResponseEntity<List<ChatMessageResponse>> getChatMessages(Principal principal, @PathVariable Long otherId){
        Long userId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(chatMessageService.getChatMessages(userId, otherId));
    }

    @PostMapping("/messages")
    ResponseEntity<ChatMessageResponse> postMessage(Principal principal, @Valid @RequestBody ChatMessageRequest request){
        Long userId = Long.parseLong(principal.getName());
        ChatMessageResponse saved = chatMessageService.saveMessage(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

}
