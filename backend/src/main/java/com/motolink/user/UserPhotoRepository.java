package com.motolink.user;

import org.springframework.data.jpa.repository.JpaRepository;

// Cheia primara a pozei este id-ul userului, deci findById(userId) aduce poza userului.
public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {
}
