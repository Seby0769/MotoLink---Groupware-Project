package com.motolink.friend;

import com.motolink.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

// O relatie intre doi useri: cerere in asteptare (PENDING) sau prietenie (ACCEPTED)
@Entity
@Table(name = "friendships")
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cine a trimis cererea
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id")
    private User requester;

    // Cine a primit cererea
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "addressee_id")
    private User addressee;

    // Perechea de useri, mereu cu id-ul mic primul (ex. "3-7"). Fiind unica, baza de date
    // nu permite doua relatii intre aceiasi useri, indiferent cine a trimis cererea.
    @Column(name = "pair_key", nullable = false, unique = true, length = 50)
    private String pairKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Friendship() {
    }

    public Friendship(User requester, User addressee) {
        this.requester = requester;
        this.addressee = addressee;
        this.pairKey = pairKey(requester.getId(), addressee.getId());
    }

    public static String pairKey(Long userId, Long otherId) {
        return Math.min(userId, otherId) + "-" + Math.max(userId, otherId);
    }

    public void accept() {
        this.status = FriendshipStatus.ACCEPTED;
    }

    public boolean isAccepted() {
        return status == FriendshipStatus.ACCEPTED;
    }

    public boolean isRequestedBy(Long userId) {
        return requester.getId().equals(userId);
    }

    // Celalalt user din relatie
    public User getOther(Long userId) {
        return isRequestedBy(userId) ? addressee : requester;
    }

    public Long getId() {
        return id;
    }

    public User getRequester() {
        return requester;
    }

    public User getAddressee() {
        return addressee;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
