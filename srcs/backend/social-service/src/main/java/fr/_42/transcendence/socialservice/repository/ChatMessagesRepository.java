package fr._42.transcendence.socialservice.repository;

import fr._42.transcendence.socialservice.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatMessagesRepository extends JpaRepository<ChatMessage, Long>{
    List<ChatMessage> findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtAsc(
            Long sender1, Long recipient1, Long sender2, Long recipient2
    );
    Optional<ChatMessage> findFirstBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtDesc(
            Long sender1, Long recipient1, Long sender2, Long recipient2
    );
    List<ChatMessage> findBySenderIdOrRecipientIdOrderByCreatedAtAsc(Long senderId, Long recipientId);
    void deleteBySenderIdOrRecipientId(Long senderId, Long recipientId);
}
