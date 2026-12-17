package com.example.anochat.DTO.responses;

import java.time.Instant;

public record FriendCodeResponse(String friendCode, Instant expiresAt, boolean codeExists){
}
