package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByOriginalId(String originalId);

    boolean existsByEmailIgnoreCase(String email);
}
