package com.motolink.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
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

    // Cautarea de prieteni, dupa username sau numele afisat
    List<User> findTop20ByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCaseOrderByUsername(
            String username, String displayName);

    // Blocheaza randul userului pana la sfarsitul tranzactiei: doua cereri simultane ale aceluiasi
    // user (ex. dublu-click pe SOS) se executa pe rand, nu in acelasi timp.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
}
