package com.example.anochat.chat;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChatType chatType;

    protected Chat () {}

    public Chat (ChatType chatType) {
        this.chatType = chatType;
    }

    public UUID getId () {
        return id;
    }

}
