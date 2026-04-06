package com.mfa.demo.repository;

import com.mfa.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);


    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /**
     * Toggle 2FA enabled flag without loading the full entity.
     */
    @Modifying
    @Query("UPDATE User u SET u.totpEnabled = :enabled WHERE u.id = :id")
    void updateTotpEnabled(Long id, boolean enabled);

    /**
     * Store a newly generated TOTP secret (pre-confirmation).
     */
    @Modifying
    @Query("UPDATE User u SET u.totpSecret = :secret WHERE u.id = :id")
    void updateTotpSecret(Long id, String secret);
}
