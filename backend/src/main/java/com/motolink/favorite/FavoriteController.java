package com.motolink.favorite;

import com.motolink.favorite.dto.FavoritesResponse;
import com.motolink.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public FavoritesResponse getFavorites(@AuthenticationPrincipal CurrentUser currentUser) {
        return favoriteService.getFavorites(currentUser.getId());
    }

    @PutMapping("/spots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addSpot(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        favoriteService.addSpot(currentUser.getId(), id);
    }

    @DeleteMapping("/spots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSpot(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        favoriteService.removeSpot(currentUser.getId(), id);
    }

    @PutMapping("/routes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addRoute(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        favoriteService.addRoute(currentUser.getId(), id);
    }

    @DeleteMapping("/routes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeRoute(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        favoriteService.removeRoute(currentUser.getId(), id);
    }
}
