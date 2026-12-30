package com.motolink.spot;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import com.motolink.user.User;

@Entity
@Table(name = "spots")
public class Spot {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 100)
        private String name;

        @Column(nullable = false)
        private Double latitude;

        @Column(nullable = false)
        private Double longitude;

        @Column(length = 500)
        private String description;

        @Column(length = 50)
        private String city;

        private Integer parkingTotal;
        private Integer parkingFree;

        // Cand a fost actualizat ultima data numarul de locuri libere
        private Instant parkingUpdatedAt;

        @Column(length = 50)
        private String parkingFee;

        @Column(length = 50)
        private String parkingSurface;

        @Column
        private Boolean parkingCctv;

        @Column
        private Boolean parkingCovered;

        @CreationTimestamp
        @Column(name = "created_at", nullable = false, updatable = false)
        private Instant createdAt;

        @ElementCollection
        @CollectionTable(name = "spot_facilities", joinColumns = @JoinColumn(name = "spot_id"))
        @Enumerated(EnumType.STRING)
        @Column(name = "facility", length = 20)
        private Set<Facility> facilities = new HashSet<>();

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "created_by")
        private User createdBy;

        protected Spot() {
        }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getParkingTotal() {
        return parkingTotal;
    }

    public void setParkingTotal(Integer parkingTotal) {
        this.parkingTotal = parkingTotal;
    }

    public Integer getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(Integer parkingFree) {
        this.parkingFree = parkingFree;
    }

    public Instant getParkingUpdatedAt() {
        return parkingUpdatedAt;
    }

    public void setParkingUpdatedAt(Instant parkingUpdatedAt) {
        this.parkingUpdatedAt = parkingUpdatedAt;
    }

    public String getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(String parkingFee) {
        this.parkingFee = parkingFee;
    }

    public String getParkingSurface() {
        return parkingSurface;
    }

    public void setParkingSurface(String parkingSurface) {
        this.parkingSurface = parkingSurface;
    }

    public Boolean getParkingCctv() {
        return parkingCctv;
    }

    public void setParkingCctv(Boolean parkingCctv) {
        this.parkingCctv = parkingCctv;
    }

    public Boolean getParkingCovered() {
        return parkingCovered;
    }

    public void setParkingCovered(Boolean parkingCovered) {
        this.parkingCovered = parkingCovered;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Set<Facility> getFacilities() {
        return facilities;
    }

    public void setFacilities(Set<Facility> facilities) {
        this.facilities = facilities;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}
