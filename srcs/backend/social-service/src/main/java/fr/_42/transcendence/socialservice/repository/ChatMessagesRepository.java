package fr._42.transcendence.socialservice.repository;

import fr._42.transcendence.socialservice.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessagesRepository extends JpaRepository<ChatMessage, Long>{
    List<ChatMessage> findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderByCreatedAtAsc(
            Long sender1, Long recipient1, Long sender2, Long recipient2
    );
}
