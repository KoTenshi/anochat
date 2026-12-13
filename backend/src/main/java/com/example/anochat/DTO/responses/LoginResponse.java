package com.example.anochat.DTO.responses;

public record LoginResponse(UserResponse userResponse, CsrfResponse csrf){
}
