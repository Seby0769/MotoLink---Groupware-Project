package com.motolink.user.dto;

// Cifrele din pagina de profil. routes = traseele adaugate de user, rides = cursele Live Ride terminate
public class UserStatsResponse {

    private final long friends;
    private final long routes;
    private final long favorites;
    private final long rides;
    private final double totalKm;

    public UserStatsResponse(long friends, long routes, long favorites, long rides, double totalKm) {
        this.friends = friends;
        this.routes = routes;
        this.favorites = favorites;
        this.rides = rides;
        this.totalKm = totalKm;
    }

    public long getFriends() {
        return friends;
    }

    public long getRoutes() {
        return routes;
    }

    public long getFavorites() {
        return favorites;
    }

    public long getRides() {
        return rides;
    }

    public double getTotalKm() {
        return totalKm;
    }
}
