package fr._42.transcendence.socialservice.service;

import fr._42.transcendence.socialservice.dto.ChatConversationResponse;
import fr._42.transcendence.socialservice.dto.ChatMessageRequest;
import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import fr._42.transcendence.socialservice.dto.FriendResponse;
import fr._42.transcendence.socialservice.entity.ChatMessage;
import fr._42.transcendence.socialservice.exception.InvalidData;
import fr._42.transcendence.socialservice.exception.NotFriendsException;
import fr._42.transcendence.socialservice.repository.ChatMessagesRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessagesRepository chatMessagesRepository;
    private final FriendshipService friendshipService;
    private final ApplicationEventPublisher events;

    public ChatMessageService(ChatMessagesRepository chatMessagesRepository,
                              FriendshipService friendshipService,
                              ApplicationEventPublisher events) {
        this.chatMessagesRepository = chatMessagesRepository;
        this.friendshipService = friendshipService;
        this.events = events;
    }

    public List<ChatMessageResponse> getChatMessages(Long userId, Long otherId) {
        if (!friendshipService.areFriends(userId, otherId)) {
            throw new NotFriendsException("Solo puedes chatear con tus amigos");
        }
        return chatMessagesRepository
                .findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtAsc(
                        userId, otherId, otherId, userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ChatMessageResponse saveMessage(Long userId, ChatMessageRequest request) {
        if (userId.equals(request.recipientId())) {
            throw new InvalidData("No puedes enviarte mensajes a ti mismo");
        }
        if (!friendshipService.areFriends(userId, request.recipientId())) {
            throw new NotFriendsException("Solo puedes chatear con tus amigos");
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

    public List<ChatConversationResponse> getConversations(Long userId) {
        List<ChatConversationResponse> result = new ArrayList<>();

        for (FriendResponse friend : friendshipService.listFriends(userId)) {
            Long friendId = friend.userId();
            chatMessagesRepository
                    .findFirstBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtDesc(
                            userId, friendId, friendId, userId)
                    .ifPresent(last -> result.add(new ChatConversationResponse(
                            friendId, last.getContent(), last.getCreatedAt())));
        }

        result.sort(Comparator.comparing(ChatConversationResponse::lastMessageAt).reversed());
        return result;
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
