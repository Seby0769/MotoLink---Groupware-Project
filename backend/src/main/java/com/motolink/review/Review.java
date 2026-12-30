package com.motolink.review;

import com.motolink.route.Route;
import com.motolink.spot.Spot;
import com.motolink.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

// Recenzia unui spot sau a unui traseu. Exact unul dintre spot si route e completat;
// un user are cel mult o recenzie pentru acelasi loc.
@Entity
@Table(name = "reviews", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"author_id", "spot_id"}),
        @UniqueConstraint(columnNames = {"author_id", "route_id"})
})
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spot_id")
    private Spot spot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    // De la 1 la 5 stele
    @Column(nullable = false)
    private Integer rating;

    @Column(length = 500)
    private String text;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Review() {
    }

    public Review(User author, Spot spot) {
        this.author = author;
        this.spot = spot;
    }

    public Review(User author, Route route) {
        this.author = author;
        this.route = route;
    }

    public Long getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public Spot getSpot() {
        return spot;
    }

    public Route getRoute() {
        return route;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
