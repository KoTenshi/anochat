package com.example.anochat.chat.chatmember;

import com.example.anochat.chat.Chat;
import com.example.anochat.user.User;
import jakarta.persistence.*;

@Entity
@IdClass(ChatmemberId.class)
public class Chatmember {
    @Id
    @ManyToOne
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @Id
    @ManyToOne
    @JoinColumn(name = "chat_id", updatable = false)
    private Chat chat;

    protected Chatmember(){}

    public Chatmember (User user, Chat chat){
        this.user = user;
        this.chat = chat;
    }


}
