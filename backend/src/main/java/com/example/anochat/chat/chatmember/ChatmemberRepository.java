package com.example.anochat.chat.chatmember;

import com.example.anochat.chat.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ChatmemberRepository
        extends JpaRepository<Chatmember, ChatmemberId> {

    @Query("select cm.chat from Chatmember cm where cm.user.id = :userId")
    List<Chat> findChatsByUserId(@Param("userId") UUID userId);

}