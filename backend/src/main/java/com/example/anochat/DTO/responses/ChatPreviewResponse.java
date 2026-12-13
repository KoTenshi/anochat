package com.example.anochat.DTO.responses;

import com.example.anochat.message.Message;

import java.util.UUID;

public record ChatPreviewResponse (UUID chatId, String textOfLatestMessage){
}
