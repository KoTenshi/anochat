package com.example.anochat.message;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageRepository
        extends JpaRepository<Message, UUID> {

    @Query("""
    select m
    from Message m
    where m.chat.id = :chatId
    order by m.createdAt desc
    """)
    List<Message> findLatestByChatId(@Param("chatId") UUID chatId, Pageable pageable);
}