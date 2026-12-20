package fr._42.transcendence.socialservice.service;

import fr._42.transcendence.socialservice.dto.ChatMessageRequest;
import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import fr._42.transcendence.socialservice.entity.ChatMessage;
import fr._42.transcendence.socialservice.exception.InvalidData;
import fr._42.transcendence.socialservice.repository.ChatMessagesRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatMessageService {

    public final ChatMessagesRepository chatMessagesRepository;
    private final ApplicationEventPublisher events;

    public ChatMessageService(ChatMessagesRepository chatMessagesRepository, ApplicationEventPublisher events) {
        this.chatMessagesRepository = chatMessagesRepository;
        this.events = events;
    }

    public List<ChatMessageResponse> getChatMessages(Long userId, Long otherId){
        return  chatMessagesRepository.
                findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtAsc(
                    userId, otherId, otherId, userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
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

        events.publishEvent(response);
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
