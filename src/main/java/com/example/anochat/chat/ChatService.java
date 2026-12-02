package com.example.anochat.chat;

import com.example.anochat.DTO.responses.CreateChatResponse;
import com.example.anochat.chat.chatmember.Chatmember;
import com.example.anochat.chat.chatmember.ChatmemberRepository;
import com.example.anochat.chat.exceptions.DirectChatAlreadyExistsException;
import com.example.anochat.chat.exceptions.InvalidFriendCodeException;
import com.example.anochat.user.User;
import com.example.anochat.user.friendcode.FriendCodeRepository;
import org.springframework.stereotype.Service;


@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final ChatmemberRepository chatmemberRepository;
    private final FriendCodeRepository friendCodeRepository;

    public ChatService (ChatRepository chatRepository, ChatmemberRepository chatmemberRepository, FriendCodeRepository friendCodeRepository) {
        this.chatRepository = chatRepository;
        this.chatmemberRepository = chatmemberRepository;
        this.friendCodeRepository = friendCodeRepository;
    }

    public CreateChatResponse createDirectChat(User requestingUser, String friendCode) {
        //Throws Exception in case that there is no corresponding entry to the provided code
        var friendCodeObject = friendCodeRepository
                .findById(friendCode)
                .orElseThrow(InvalidFriendCodeException::new);

        var otherUser = friendCodeObject.getUser();

        //Throws Exception in case there is already a DIRECT Chat between two users
        if (chatRepository.existsBetweenUsers(requestingUser.getId(), otherUser.getId(), ChatType.DIRECT)){
            throw new DirectChatAlreadyExistsException();
        }

        //Create both the new chat entity and the two corresponding memberships of the users involved
        Chat createdChat = chatRepository.save(new Chat(ChatType.DIRECT));
        chatmemberRepository.save(new Chatmember(requestingUser, createdChat));
        chatmemberRepository.save(new Chatmember(otherUser, createdChat));

        return new CreateChatResponse(createdChat.getId(), "Direct chat has been created successfully");

    }
}
