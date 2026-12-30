package com.motolink.favorite;

import com.motolink.route.Route;
import com.motolink.spot.Spot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    long countByUserId(Long userId);

    // ---------- Spoturi ----------

    boolean existsByUserIdAndSpotId(Long userId, Long spotId);

    void deleteByUserIdAndSpotId(Long userId, Long spotId);

    // Cand se sterge spotul, dispare de la favoritele tuturor
    void deleteBySpotId(Long spotId);

    @Query("select f.spot from Favorite f where f.user.id = :userId order by f.id desc")
    List<Spot> findSpots(@Param("userId") Long userId);

    @Query("select f.spot.id from Favorite f where f.user.id = :userId and f.spot is not null")
    Set<Long> findSpotIds(@Param("userId") Long userId);

    // ---------- Trasee ----------

    boolean existsByUserIdAndRouteId(Long userId, Long routeId);

    void deleteByUserIdAndRouteId(Long userId, Long routeId);

    // Cand se sterge traseul, dispare de la favoritele tuturor
    void deleteByRouteId(Long routeId);

    @Query("select f.route from Favorite f where f.user.id = :userId order by f.id desc")
    List<Route> findRoutes(@Param("userId") Long userId);

    @Query("select f.route.id from Favorite f where f.user.id = :userId and f.route is not null")
    Set<Long> findRouteIds(@Param("userId") Long userId);
}
