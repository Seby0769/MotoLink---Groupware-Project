package com.motolink.user;

import com.motolink.security.CurrentUser;
import com.motolink.user.dto.MyProfileResponse;
import com.motolink.user.dto.PhotoResponse;
import com.motolink.user.dto.PublicProfileResponse;
import com.motolink.user.dto.UpdateProfileRequest;
import com.motolink.user.dto.UserStatsResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// Toate endpoint-urile de aici cer login (vezi SecurityConfig).
// @AuthenticationPrincipal ne da userul logat, luat de Spring Security din sesiune.
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserStatsService userStatsService;

    public UserController(UserService userService, UserStatsService userStatsService) {
        this.userService = userService;
        this.userStatsService = userStatsService;
    }

    // ---------- Profilul meu ----------

    @GetMapping("/me")
    public MyProfileResponse getMyProfile(@AuthenticationPrincipal CurrentUser currentUser) {
        return userService.getMyProfile(currentUser.getId());
    }

    @PutMapping("/me")
    public MyProfileResponse updateMyProfile(@AuthenticationPrincipal CurrentUser currentUser,
                                             @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(currentUser.getId(), request);
    }

    // Cifrele din pagina de profil: prieteni, trasee, favorite, curse, kilometri
    @GetMapping("/me/stats")
    public UserStatsResponse getMyStats(@AuthenticationPrincipal CurrentUser currentUser) {
        return userStatsService.getStats(currentUser.getId());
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
    public void uploadMyPhoto(@AuthenticationPrincipal CurrentUser currentUser,
                              @RequestParam("file") MultipartFile file) {
        userService.uploadPhoto(currentUser.getId(), file);
    }

    @DeleteMapping("/me/photo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMyPhoto(@AuthenticationPrincipal CurrentUser currentUser) {
        userService.deletePhoto(currentUser.getId());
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
