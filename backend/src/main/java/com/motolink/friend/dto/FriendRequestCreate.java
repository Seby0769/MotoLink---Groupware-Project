package com.motolink.friend.dto;

import jakarta.validation.constraints.NotNull;

// Cererea de prietenie: id-ul userului pe care vreau sa-l adaug
public class FriendRequestCreate {

    @NotNull(message = "Userul este obligatoriu")
    private Long userId;

    public FriendRequestCreate() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
