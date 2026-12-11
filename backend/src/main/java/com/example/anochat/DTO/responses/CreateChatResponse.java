package com.example.anochat.DTO.responses;

import java.util.UUID;

public record CreateChatResponse(UUID chatId, String message){
}
