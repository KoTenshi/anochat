package com.example.anochat.user.friendcode;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface FriendCodeRepository extends JpaRepository<FriendCode, String> {
    @Transactional
    long deleteByUser_Id (UUID userId);

    @Transactional
    long deleteByExpiresAtLessThanEqual(Instant now);

    Optional<FriendCode> findByUser_IdAndExpiresAtAfter(
            UUID userId,
            Instant now
    );

    Optional<FriendCode> findByCodeAndExpiresAtAfter(String code, Instant now);

}
