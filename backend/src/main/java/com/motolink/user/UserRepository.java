package com.motolink.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Username-ul si emailul se salveaza mereu cu litere mici (se ocupa UserService),
// deci cautarile de aici primesc si ele valori deja transformate in litere mici.
public interface UserRepository extends JpaRepository<User, Long> {

    // Login: userul poate scrie fie username-ul, fie emailul in acelasi camp.
    // Apel: findByUsernameOrEmail(text, text)
    Optional<User> findByUsernameOrEmail(String username, String email);

    // Inregistrare: verificam inainte de salvare daca sunt deja folosite.
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
