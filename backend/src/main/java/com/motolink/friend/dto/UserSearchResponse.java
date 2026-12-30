package com.motolink.friend.dto;

import com.motolink.friend.FriendshipState;
import com.motolink.user.dto.UserSummaryResponse;

// Un rezultat al cautarii de useri, cu relatia pe care o am cu el
public class UserSearchResponse {

    private final UserSummaryResponse user;
    private final FriendshipState state;

    public UserSearchResponse(UserSummaryResponse user, FriendshipState state) {
        this.user = user;
        this.state = state;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public FriendshipState getState() {
        return state;
    }
}
