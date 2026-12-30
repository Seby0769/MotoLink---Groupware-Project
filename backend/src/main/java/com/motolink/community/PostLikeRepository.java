package com.motolink.community;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    void deleteByPostIdAndUserId(Long postId, Long userId);

    void deleteByPostId(Long postId);

    @Query("select x.post.id as postId, count(x) as total from PostLike x where x.post.id in :ids group by x.post.id")
    List<PostCount> countByPosts(@Param("ids") Collection<Long> postIds);

    // Dintre postarile date, cele apreciate de mine
    @Query("select x.post.id from PostLike x where x.user.id = :userId and x.post.id in :ids")
    Set<Long> findLikedPostIds(@Param("userId") Long userId, @Param("ids") Collection<Long> postIds);
}
