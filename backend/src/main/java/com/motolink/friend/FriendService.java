package com.motolink.friend;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.BadRequestException;
import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.friend.dto.FriendRequestResponse;
import com.motolink.friend.dto.UserSearchResponse;
import com.motolink.user.User;
import com.motolink.user.UserRepository;
import com.motolink.user.dto.UserSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FriendService {

    private static final int MIN_SEARCH_LENGTH = 2;

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendService(FriendshipRepository friendshipRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    // ---------- Citire ----------

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> getFriends(Long userId) {
        return findFriends(userId).stream()
                .map(UserSummaryResponse::from)
                .toList();
    }

    // Folosita si de Live Ride si SOS, ca sa stie pe cine anunta
    @Transactional(readOnly = true)
    public List<User> findFriends(Long userId) {
        return friendshipRepository.findAllOfUser(userId).stream()
                .filter(Friendship::isAccepted)
                .map(friendship -> friendship.getOther(userId))
                .toList();
    }

    // Cererile in asteptare: primite (REQUEST_RECEIVED) si trimise (REQUEST_SENT)
    @Transactional(readOnly = true)
    public List<FriendRequestResponse> getRequests(Long userId) {
        return friendshipRepository.findAllOfUser(userId).stream()
                .filter(friendship -> !friendship.isAccepted())
                .map(friendship -> toRequest(friendship, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserSearchResponse> search(Long userId, String text) {
        String query = TextUtils.clean(text);
        if (query == null || query.length() < MIN_SEARCH_LENGTH) {
            throw new BadRequestException("Scrie cel putin 2 caractere");
        }

        Map<Long, FriendshipState> states = new HashMap<>();
        for (Friendship friendship : friendshipRepository.findAllOfUser(userId)) {
            states.put(friendship.getOther(userId).getId(), stateFor(friendship, userId));
        }

        return userRepository
                .findTop20ByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCaseOrderByUsername(query, query)
                .stream()
                .filter(user -> !user.getId().equals(userId))
                .map(user -> new UserSearchResponse(UserSummaryResponse.from(user),
                        states.getOrDefault(user.getId(), FriendshipState.NONE)))
                .toList();
    }

    // ---------- Cereri de prietenie ----------

    @Transactional
    public FriendRequestResponse sendRequest(Long userId, Long otherId) {
        if (userId.equals(otherId)) {
            throw new BadRequestException("Nu te poti adauga pe tine ca prieten");
        }
        User other = userRepository.findById(otherId)
                .orElseThrow(() -> new NotFoundException("Userul nu exista"));

        Friendship existing = friendshipRepository.findByPairKey(Friendship.pairKey(userId, otherId))
                .orElse(null);
        if (existing == null) {
            User me = userRepository.getReferenceById(userId);
            return toRequest(friendshipRepository.save(new Friendship(me, other)), userId);
        }
        if (existing.isAccepted()) {
            throw new ConflictException("Sunteti deja prieteni");
        }
        if (existing.isRequestedBy(userId)) {
            throw new ConflictException("Ai trimis deja o cerere acestui user");
        }
        // Celalalt imi trimisese deja o cerere: amandoi vrem, deci devenim prieteni
        existing.accept();
        return toRequest(existing, userId);
    }

    @Transactional
    public FriendRequestResponse acceptRequest(Long userId, Long requestId) {
        Friendship friendship = findPending(userId, requestId);
        if (friendship.isRequestedBy(userId)) {
            throw new BadRequestException("Doar cel care a primit cererea o poate accepta");
        }
        friendship.accept();
        return toRequest(friendship, userId);
    }

    // Refuzata de cel care a primit-o sau anulata de cel care a trimis-o
    @Transactional
    public void deleteRequest(Long userId, Long requestId) {
        friendshipRepository.delete(findPending(userId, requestId));
    }

    @Transactional
    public void removeFriend(Long userId, Long friendId) {
        Friendship friendship = friendshipRepository.findByPairKey(Friendship.pairKey(userId, friendId))
                .filter(Friendship::isAccepted)
                .orElseThrow(() -> new NotFoundException("Nu sunteti prieteni"));
        friendshipRepository.delete(friendship);
    }

    // ---------- Metode ajutatoare ----------

    // O cerere straina da tot 404, ca sa nu se afle ca exista
    private Friendship findPending(Long userId, Long requestId) {
        return friendshipRepository.findById(requestId)
                .filter(friendship -> !friendship.isAccepted())
                .filter(friendship -> friendship.getRequester().getId().equals(userId)
                        || friendship.getAddressee().getId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Cererea nu exista"));
    }

    private static FriendshipState stateFor(Friendship friendship, Long userId) {
        if (friendship.isAccepted()) {
            return FriendshipState.FRIENDS;
        }
        return friendship.isRequestedBy(userId) ? FriendshipState.REQUEST_SENT : FriendshipState.REQUEST_RECEIVED;
    }

    private static FriendRequestResponse toRequest(Friendship friendship, Long userId) {
        return new FriendRequestResponse(friendship.getId(),
                UserSummaryResponse.from(friendship.getOther(userId)),
                stateFor(friendship, userId),
                friendship.getCreatedAt());
    }
}
