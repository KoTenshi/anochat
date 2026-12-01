package com.example.anochat.user.friendcode;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class FriendCodeCleanup {

    private final FriendCodeRepository repository;

    public FriendCodeCleanup(FriendCodeRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelay = 60_000)
    public void deleteExpiredCodes() {
        repository.deleteByExpiresAtLessThanEqual(Instant.now());
    }
}