package com.example.anochat.chat.chatmember;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatmemberRepository
        extends JpaRepository<Chatmember, ChatmemberId> {
}