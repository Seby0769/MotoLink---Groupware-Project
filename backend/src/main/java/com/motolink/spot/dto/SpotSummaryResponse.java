package com.motolink.spot.dto;

public class SpotSummaryResponse {

    private final Long id;
    private final String name;
    private final String city;
    private final Double latitude;
    private final Double longitude;
    private final Double averageRating;
    private final long reviewCount;
    private final boolean favorite;

    public SpotSummaryResponse(Long id, String name, String city, Double latitude, Double longitude,
                               Double averageRating, long reviewCount, boolean favorite) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
        this.favorite = favorite;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public boolean isFavorite() {
        return favorite;
    }
}
