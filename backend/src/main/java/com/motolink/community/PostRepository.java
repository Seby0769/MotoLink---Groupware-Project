package com.motolink.community;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    // Pageable = ce pagina vrem si cate postari are o pagina
    @EntityGraph(attributePaths = "author")
    List<Post> findAllByOrderByIdDesc(Pageable pageable);
}
