package org.example.morocco_ascendant_platform.repository;

import org.example.morocco_ascendant_platform.model.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    void deleteByUser(org.example.morocco_ascendant_platform.model.User user);
}
