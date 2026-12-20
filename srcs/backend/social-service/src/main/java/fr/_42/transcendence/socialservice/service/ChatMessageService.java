package fr._42.transcendence.socialservice.service;

import fr._42.transcendence.socialservice.dto.ChatMessageRequest;
import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import fr._42.transcendence.socialservice.entity.ChatMessage;
import fr._42.transcendence.socialservice.exception.InvalidData;
import fr._42.transcendence.socialservice.repository.ChatMessagesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageService {

    public final ChatMessagesRepository chatMessagesRepository;

    public ChatMessageService(ChatMessagesRepository chatMessagesRepository) {
        this.chatMessagesRepository = chatMessagesRepository;
    }

    public List<ChatMessageResponse> getChatMessages(Long userId, Long otherId){
        return  chatMessagesRepository.
                findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtAsc(
                    userId, otherId, otherId, userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ChatMessageResponse saveMessage(Long userId, ChatMessageRequest request){
        if (userId.equals(request.recipientId())) {
            throw new InvalidData("No puedes enviarte mensajes a ti mismo");
        }

        ChatMessage message = new ChatMessage();
        message.setSenderId(userId);
        message.setRecipientId(request.recipientId());
        message.setContent(request.content().trim());

        ChatMessage saved = chatMessagesRepository.save(message);
        ChatMessageResponse response = toResponse(saved);

        return response;
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getSenderId(),
                message.getRecipientId(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
