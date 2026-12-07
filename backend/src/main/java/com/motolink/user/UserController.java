package com.motolink.user;

import com.motolink.user.dto.MyProfileResponse;
import com.motolink.user.dto.PhotoResponse;
import com.motolink.user.dto.PublicProfileResponse;
import com.motolink.user.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// TEMPORAR: "cine sunt eu" vine din headerul X-User-Id.
// La pasul Spring Security il inlocuim cu userul logat (din sesiune).
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final String CURRENT_USER_HEADER = "X-User-Id";

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ---------- Profilul meu ----------

    @GetMapping("/me")
    public MyProfileResponse getMyProfile(@RequestHeader(CURRENT_USER_HEADER) Long currentUserId) {
        return userService.getMyProfile(currentUserId);
    }

    @PutMapping("/me")
    public MyProfileResponse updateMyProfile(@RequestHeader(CURRENT_USER_HEADER) Long currentUserId,
                                             @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(currentUserId, request);
    }

    // ---------- Profilul altcuiva ----------

    @GetMapping("/{id}")
    public PublicProfileResponse getPublicProfile(@PathVariable Long id) {
        return userService.getPublicProfile(id);
    }

    // ---------- Poza de profil ----------

    // Formular multipart cu un camp "file" care contine imaginea
    @PutMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void uploadMyPhoto(@RequestHeader(CURRENT_USER_HEADER) Long currentUserId,
                              @RequestParam("file") MultipartFile file) {
        userService.uploadPhoto(currentUserId, file);
    }

    @DeleteMapping("/me/photo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMyPhoto(@RequestHeader(CURRENT_USER_HEADER) Long currentUserId) {
        userService.deletePhoto(currentUserId);
    }

    // Raspunsul este imaginea propriu-zisa, nu JSON: se poate folosi direct in <img src="...">
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        PhotoResponse photo = userService.getPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                .body(photo.getData());
    }
}
