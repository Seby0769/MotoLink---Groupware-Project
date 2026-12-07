package com.motolink.user;

import com.motolink.user.dto.MyProfileResponse;
import com.motolink.user.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Inregistrare (si, la pasul Spring Security, login/logout)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/auth/register  ->  201 Created + profilul noului user
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MyProfileResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }
}
