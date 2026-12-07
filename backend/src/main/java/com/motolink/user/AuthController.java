package com.motolink.user;

import com.motolink.security.AuthSessionService;
import com.motolink.security.CurrentUser;
import com.motolink.user.dto.LoginRequest;
import com.motolink.user.dto.MyProfileResponse;
import com.motolink.user.dto.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Inregistrare si login. Logout-ul (POST /api/auth/logout) il face Spring Security
// direct, configurat in SecurityConfig.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthSessionService authSessionService;

    public AuthController(UserService userService, AuthSessionService authSessionService) {
        this.userService = userService;
        this.authSessionService = authSessionService;
    }

    // POST /api/auth/register  ->  201 Created + profilul; userul e logat automat
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MyProfileResponse register(@Valid @RequestBody RegisterRequest request,
                                      HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        MyProfileResponse profile = userService.register(request);
        authSessionService.loginAfterRegister(profile.getUsername(), request.isRememberMe(),
                httpRequest, httpResponse);
        return profile;
    }

    // POST /api/auth/login  ->  200 + profilul, sau 401 daca datele sunt gresite
    @PostMapping("/login")
    public MyProfileResponse login(@Valid @RequestBody LoginRequest request,
                                   HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        CurrentUser user = authSessionService.login(request.getLogin(), request.getPassword(),
                request.isRememberMe(), httpRequest, httpResponse);
        return userService.getMyProfile(user.getId());
    }
}
