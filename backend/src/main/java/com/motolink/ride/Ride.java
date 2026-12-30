package com.motolink.ride;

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

import java.time.Instant;

// O cursa Live Ride. Cat timp endedAt e null, cursa este activa.
@Entity
@Table(name = "rides")
public class Ride {

    // Un salt mai mare de 2 km intre doua pozitii e o eroare GPS (aceeasi regula ca in frontend)
    private static final double MAX_JUMP_METERS = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "distance_meters", nullable = false)
    private double distanceMeters;

    // Ultima pozitie cunoscuta; null pana la primul semnal GPS
    private Double latitude;
    private Double longitude;

    @Column(name = "speed_kmh")
    private Double speedKmh;

    @Column(name = "last_update_at")
    private Instant lastUpdateAt;

    protected Ride() {
    }

    public Ride(User user) {
        this.user = user;
    }

    public void moveTo(double newLatitude, double newLongitude, Double newSpeedKmh) {
        if (latitude != null) {
            double meters = GeoUtils.distanceMeters(latitude, longitude, newLatitude, newLongitude);
            if (meters <= MAX_JUMP_METERS) {
                distanceMeters += meters;
            }
        }
        latitude = newLatitude;
        longitude = newLongitude;
        speedKmh = newSpeedKmh;
        lastUpdateAt = Instant.now();
    }

    public void end() {
        endedAt = Instant.now();
        speedKmh = null;
    }

    public boolean isActive() {
        return endedAt == null;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getSpeedKmh() {
        return speedKmh;
    }

    public Instant getLastUpdateAt() {
        return lastUpdateAt;
    }
}
