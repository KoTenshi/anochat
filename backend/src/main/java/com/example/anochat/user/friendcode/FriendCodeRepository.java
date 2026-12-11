package com.example.anochat.user.friendcode;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface FriendCodeRepository extends JpaRepository<FriendCode, String> {
    @Transactional
    long deleteByUser_Id (UUID userId);

    @Transactional
    long deleteByExpiresAtLessThanEqual(Instant now);

}
