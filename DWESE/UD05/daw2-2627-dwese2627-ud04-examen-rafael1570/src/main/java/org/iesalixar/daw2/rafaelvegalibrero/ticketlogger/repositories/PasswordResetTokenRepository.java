package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.repositories;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.entities.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Query("select t.user.id from PasswordResetToken t where t.tokenHash = :tokenHash")
    Optional<Long> findUserIdByTokenHash(String tokenHash);

    boolean existsByTokenHashAndUsedAtIsNullAndExpiresAtAfterAndUserActiveTrue(String tokenHash, LocalDateTime now);

    @Modifying
    @Query("""
            update PasswordResetToken t set t.usedAt = :now
            where t.user.id = :userId and t.usedAt is null and t.expiresAt > :now
            """)
    void invalidateAllActiveTokensForUser(Long userId, LocalDateTime now);

    @Modifying
    @Query("""
            update PasswordResetToken t set t.usedAt = :now
            where t.tokenHash = :tokenHash and t.usedAt is null and t.expiresAt > :now
            """)
    int consumeValidToken(String tokenHash, LocalDateTime now);

    @Modifying
    @Transactional
    @Query("delete from PasswordResetToken t where t.expiresAt <= :now or t.usedAt is not null")
    int deleteOldTokens(LocalDateTime now);
}
