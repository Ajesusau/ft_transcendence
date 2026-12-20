package fr._42.transcendence.socialservice.repository;

import fr._42.transcendence.socialservice.entity.Friendship;
import fr._42.transcendence.socialservice.entity.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Optional<Friendship> findByRequesterIdAndAddresseeIdAndStatus(Long requesterId, Long addresseeId, FriendshipStatus friendshipStatus);
    boolean existsByRequesterIdAndAddresseeId(Long requesterId, Long addresseeId);
    List<Friendship> findAllByRequesterIdAndStatus(Long userId, FriendshipStatus friendshipStatus);
    List<Friendship> findAllByAddresseeIdAndStatus(Long userId, FriendshipStatus status);
    List<Friendship> findAllByRequesterIdOrAddresseeId(Long requesterId, Long addresseeId);
    void deleteByRequesterIdOrAddresseeId(Long requesterId, Long addresseeId);
}
