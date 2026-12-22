package fr._42.transcendence.socialservice.service;

import fr._42.transcendence.socialservice.dto.ChatMessageResponse;
import fr._42.transcendence.socialservice.dto.FriendshipExportDto;
import fr._42.transcendence.socialservice.dto.SocialUserDataExportResponse;
import fr._42.transcendence.socialservice.repository.ChatMessagesRepository;
import fr._42.transcendence.socialservice.repository.FriendshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InternalUserDataService {

    private final FriendshipRepository friendshipRepository;
    private final ChatMessagesRepository chatMessagesRepository;


    public InternalUserDataService(FriendshipRepository friendshipRepository, ChatMessagesRepository chatMessagesRepository) {
        this.friendshipRepository = friendshipRepository;
        this.chatMessagesRepository = chatMessagesRepository;
    }

    public SocialUserDataExportResponse exportUserData(Long userId) {
        List<FriendshipExportDto> friendships = friendshipRepository
                .findAllByRequesterIdOrAddresseeId(userId, userId)
                .stream()
                .map(f -> new FriendshipExportDto(f.getId(), f.getRequesterId(), f.getAddresseeId(), f.getStatus()))
                .toList();

        List<ChatMessageResponse> messages = chatMessagesRepository
                .findBySenderIdOrRecipientIdOrderByCreatedAtAsc(userId, userId)
                .stream()
                .map(m -> new ChatMessageResponse(m.getId(), m.getSenderId(), m.getRecipientId(), m.getContent(), m.getCreatedAt()))
                .toList();

        return new SocialUserDataExportResponse(friendships, messages);
    }

    @Transactional
    public void deleteUserData(Long userId) {
        chatMessagesRepository.deleteBySenderIdOrRecipientId(userId, userId);
        friendshipRepository.deleteByRequesterIdOrAddresseeId(userId, userId);
    }
}
