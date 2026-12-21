package fr._42.transcendence.socialservice.service;

import java.util.List;
import java.util.stream.Stream;

import jakarta.transaction.Transactional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import fr._42.transcendence.socialservice.dto.FriendResponse;
import fr._42.transcendence.socialservice.dto.FriendshipEvent;
import fr._42.transcendence.socialservice.entity.Friendship;
import fr._42.transcendence.socialservice.entity.FriendshipStatus;
import fr._42.transcendence.socialservice.exception.FriendshipAlreadyExistsException;
import fr._42.transcendence.socialservice.exception.FriendshipNotFoundException;
import fr._42.transcendence.socialservice.exception.InvalidData;
import fr._42.transcendence.socialservice.exception.UserNotFoundException;
import fr._42.transcendence.socialservice.repository.FriendshipRepository;

@Service
public class FriendshipService {

    public final FriendshipRepository		friendshipRepository;
	public final ApplicationEventPublisher	events;
    private final RestClient				restClient = RestClient.create();

    public FriendshipService(FriendshipRepository friendshipRepository, 
							ApplicationEventPublisher events) {
        this.friendshipRepository = friendshipRepository;
		this.events = events;
    }

	@Transactional
    public synchronized void sendRequest(Long requesterId, Long addresseeId, String authHeader){
        if (requesterId.equals(addresseeId)) {
            throw new InvalidData("No puedes enviarte una solicitud a ti mismo");
        }

        try {
            restClient.get()
                    .uri("http://user-service:8080/user/{id}", addresseeId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new UserNotFoundException("Usuario no encontrado");
        }

        if (friendshipRepository.existsByRequesterIdAndAddresseeId(requesterId, addresseeId)
                || friendshipRepository.existsByRequesterIdAndAddresseeId(addresseeId, requesterId)) {
            throw new FriendshipAlreadyExistsException("Ya existe una relación de amistad");
        }

        Friendship friendship = new Friendship();
        friendship.setRequesterId(requesterId);
        friendship.setAddresseeId(addresseeId);
        friendship.setStatus(FriendshipStatus.PENDING);
        friendshipRepository.save(friendship);
		events.publishEvent(new FriendshipEvent("REQUESTED", requesterId, addresseeId));
    }

	@Transactional
    public void acceptRequest(Long addresseeId, Long requesterId){
        Friendship friendship = friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(requesterId, addresseeId, FriendshipStatus.PENDING)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(friendship);
		events.publishEvent(new FriendshipEvent("ACCEPTED", requesterId, addresseeId));
    }

	@Transactional
    public void rejectRequest(Long addresseeId, Long requesterId){
        Friendship friendship = friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(requesterId, addresseeId, FriendshipStatus.PENDING)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendshipRepository.delete(friendship);
		events.publishEvent(new FriendshipEvent("REJECTED",requesterId, addresseeId));
    }

	@Transactional
    public void cancelRequest(Long requesterId, Long addresseeId){
        Friendship friendship = friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(requesterId, addresseeId, FriendshipStatus.PENDING)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendshipRepository.delete(friendship);
		events.publishEvent(new FriendshipEvent("CANCELLED", requesterId, addresseeId));
    }

	@Transactional
    public void removeFriend(Long userId, Long friendId){
        Friendship friendship = friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(userId, friendId, FriendshipStatus.ACCEPTED)
                .or(() -> friendshipRepository.findByRequesterIdAndAddresseeIdAndStatus(
                        friendId, userId, FriendshipStatus.ACCEPTED))
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));

        friendshipRepository.delete(friendship);
		events.publishEvent(new FriendshipEvent("REMOVED", friendship.getRequesterId(), friendship.getAddresseeId()));
    }

    public List<FriendResponse> listFriends(Long userId){
        List<FriendResponse> asRequester = friendshipRepository
                .findAllByRequesterIdAndStatus(userId, FriendshipStatus.ACCEPTED)
                .stream()
                .map(f -> new FriendResponse(f.getAddresseeId()))
                .toList();

        List<FriendResponse> asAddressee = friendshipRepository
                .findAllByAddresseeIdAndStatus(userId, FriendshipStatus.ACCEPTED)
                .stream()
                .map(f -> new FriendResponse(f.getRequesterId()))
                .toList();

        return Stream.concat(asRequester.stream(), asAddressee.stream()).toList();
    }

    public List<FriendResponse> listIncomingRequests(Long userId){
        return friendshipRepository
                .findAllByAddresseeIdAndStatus(userId, FriendshipStatus.PENDING)
                .stream()
                .map(f -> new FriendResponse(f.getRequesterId()))
                .toList();
    }

    public boolean areFriends(Long u1, Long u2) {
        return friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(u1, u2, FriendshipStatus.ACCEPTED)
                .isPresent()
            || friendshipRepository
                .findByRequesterIdAndAddresseeIdAndStatus(u2, u1, FriendshipStatus.ACCEPTED)
                .isPresent();
    }

    public List<FriendResponse> listIncomingRequestsSend(Long userId) {
        return friendshipRepository
                .findAllByRequesterIdAndStatus(userId, FriendshipStatus.PENDING)
                .stream()
                .map(f -> new FriendResponse(f.getAddresseeId()))
                .toList();
    }
}
