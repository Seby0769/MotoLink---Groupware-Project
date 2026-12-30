package com.motolink.friend;

import com.motolink.friend.dto.FriendRequestCreate;
import com.motolink.friend.dto.FriendRequestResponse;
import com.motolink.friend.dto.UserSearchResponse;
import com.motolink.security.CurrentUser;
import com.motolink.user.dto.UserSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendService friendService;

    public FriendController(FriendService friendService) {
        this.friendService = friendService;
    }

    @GetMapping
    public List<UserSummaryResponse> getFriends(@AuthenticationPrincipal CurrentUser currentUser) {
        return friendService.getFriends(currentUser.getId());
    }

    // GET /api/friends/search?q=alex  ->  cauta in username si in numele afisat
    @GetMapping("/search")
    public List<UserSearchResponse> search(@AuthenticationPrincipal CurrentUser currentUser,
                                           @RequestParam("q") String text) {
        return friendService.search(currentUser.getId(), text);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFriend(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long userId) {
        friendService.removeFriend(currentUser.getId(), userId);
    }

    // ---------- Cereri de prietenie ----------

    @GetMapping("/requests")
    public List<FriendRequestResponse> getRequests(@AuthenticationPrincipal CurrentUser currentUser) {
        return friendService.getRequests(currentUser.getId());
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public FriendRequestResponse sendRequest(@AuthenticationPrincipal CurrentUser currentUser,
                                             @Valid @RequestBody FriendRequestCreate request) {
        return friendService.sendRequest(currentUser.getId(), request.getUserId());
    }

    @PostMapping("/requests/{id}/accept")
    public FriendRequestResponse acceptRequest(@AuthenticationPrincipal CurrentUser currentUser,
                                               @PathVariable Long id) {
        return friendService.acceptRequest(currentUser.getId(), id);
    }

    @DeleteMapping("/requests/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRequest(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        friendService.deleteRequest(currentUser.getId(), id);
    }
}
