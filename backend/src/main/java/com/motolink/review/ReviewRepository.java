package com.motolink.review;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ---------- Spoturi ----------

    // EntityGraph aduce si autorul in aceeasi interogare
    @EntityGraph(attributePaths = "author")
    List<Review> findBySpotIdOrderByIdDesc(Long spotId);

    boolean existsByAuthorIdAndSpotId(Long authorId, Long spotId);

    void deleteBySpotId(Long spotId);

    @Query("""
            select r.spot.id as targetId, avg(r.rating) as average, count(r) as total
            from Review r
            where r.spot.id in :ids
            group by r.spot.id
            """)
    List<RatingStats> findSpotRatings(@Param("ids") Collection<Long> ids);

    // ---------- Trasee ----------

    // EntityGraph aduce si autorul in aceeasi interogare
    @EntityGraph(attributePaths = "author")
    List<Review> findByRouteIdOrderByIdDesc(Long routeId);

    boolean existsByAuthorIdAndRouteId(Long authorId, Long routeId);

    void deleteByRouteId(Long routeId);

    @Query("""
            select r.route.id as targetId, avg(r.rating) as average, count(r) as total
            from Review r
            where r.route.id in :ids
            group by r.route.id
            """)
    List<RatingStats> findRouteRatings(@Param("ids") Collection<Long> ids);
}
