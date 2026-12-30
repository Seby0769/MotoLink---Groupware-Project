package com.motolink.community;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

    @EntityGraph(attributePaths = "author")
    List<PostComment> findByPostIdOrderById(Long postId);

    Optional<PostComment> findByIdAndPostId(Long id, Long postId);

    void deleteByPostId(Long postId);

    @Query("select x.post.id as postId, count(x) as total from PostComment x where x.post.id in :ids group by x.post.id")
    List<PostCount> countByPosts(@Param("ids") Collection<Long> postIds);
}
