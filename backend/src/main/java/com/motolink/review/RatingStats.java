package com.motolink.review;

// Rezultatul unei interogari cu GROUP BY: media si numarul recenziilor unui spot/traseu.
// Spring Data completeaza metodele din coloanele cu acelasi nume (as targetId, as average, as total).
public interface RatingStats {

    Long getTargetId();

    Double getAverage();

    Long getTotal();
}
