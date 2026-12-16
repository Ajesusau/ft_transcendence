package fr._42.transcendence.socialservice.service;

import fr._42.transcendence.socialservice.repository.FriendshipRepository;
import org.springframework.stereotype.Service;

@Service
public class FriendshipService {

    public final FriendshipRepository friendshipRepository;

    public FriendshipService(FriendshipRepository friendshipRepository) {
        this.friendshipRepository = friendshipRepository;
    }
}
