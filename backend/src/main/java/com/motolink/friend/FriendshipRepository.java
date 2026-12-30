package com.motolink.friend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Optional<Friendship> findByPairKey(String pairKey);

    // "join fetch" aduce si userii in aceeasi interogare, ca sa nu facem cate una pentru fiecare
    @Query("""
            select f from Friendship f
            join fetch f.requester
            join fetch f.addressee
            where f.requester.id = :userId or f.addressee.id = :userId
            order by f.id
            """)
    List<Friendship> findAllOfUser(@Param("userId") Long userId);

    @Query("""
            select count(f) from Friendship f
            where f.status = com.motolink.friend.FriendshipStatus.ACCEPTED
              and (f.requester.id = :userId or f.addressee.id = :userId)
            """)
    long countFriends(@Param("userId") Long userId);
}
