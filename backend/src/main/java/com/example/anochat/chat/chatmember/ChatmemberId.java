package com.example.anochat.chat.chatmember;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ChatmemberId implements Serializable {
    private UUID user;
    private UUID chat;

    public ChatmemberId() {}

    public ChatmemberId(UUID user, UUID chat) {
        this.user = user;
        this.chat = chat;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChatmemberId that)) return false;
        return Objects.equals(user, that.user)
                && Objects.equals(chat, that.chat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, chat);
    }
}