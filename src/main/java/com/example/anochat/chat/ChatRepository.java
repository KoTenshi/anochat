package com.example.anochat.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ChatRepository extends JpaRepository <Chat, UUID> {

    @Query("""
    select case when count(a) > 0 then true else false end
    from Chatmember a, Chatmember b
    where a.chat = b.chat
      and a.chat.chatType = :chatType
      and a.user.id = :firstUserId
      and b.user.id = :secondUserId
    """)
    boolean existsBetweenUsers(@Param("firstUserId") UUID firstUserId,
                               @Param("secondUserId") UUID secondUserId,
                               @Param("chatType") ChatType chatType);

}
