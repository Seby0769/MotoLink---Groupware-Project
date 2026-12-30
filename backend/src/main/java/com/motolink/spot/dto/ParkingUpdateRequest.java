package com.motolink.spot.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// Un user raporteaza cate locuri de parcare sunt libere acum
public class ParkingUpdateRequest {

    @NotNull(message = "Numarul de locuri libere este obligatoriu")
    @PositiveOrZero(message = "Valoarea nu poate fi negativa")
    private Integer parkingFree;

    public ParkingUpdateRequest() {
    }

    public Integer getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(Integer parkingFree) {
        this.parkingFree = parkingFree;
    }
}
