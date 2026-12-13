package com.example.anochat.chat;

import com.example.anochat.DTO.responses.ChatPreviewResponse;
import com.example.anochat.DTO.responses.CreateChatResponse;
import com.example.anochat.chat.chatmember.Chatmember;
import com.example.anochat.chat.chatmember.ChatmemberRepository;
import com.example.anochat.chat.exceptions.DirectChatAlreadyExistsException;
import com.example.anochat.chat.exceptions.InvalidFriendCodeException;
import com.example.anochat.message.MessageRepository;
import com.example.anochat.user.User;
import com.example.anochat.user.friendcode.FriendCodeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ChatmemberRepository chatmemberRepository;
    private final FriendCodeRepository friendCodeRepository;

    public ChatService (ChatRepository chatRepository,
                        ChatmemberRepository chatmemberRepository,
                        FriendCodeRepository friendCodeRepository,
                        MessageRepository messageRepository) {
        this.chatRepository = chatRepository;
        this.chatmemberRepository = chatmemberRepository;
        this.friendCodeRepository = friendCodeRepository;
        this.messageRepository = messageRepository;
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

    public List<ChatPreviewResponse> getPreviewOfAllChats (User requestingUser) {
        List<Chat> allChatsOfRequestingUser = chatmemberRepository.findChatsByUserId(requestingUser.getId());
        List<ChatPreviewResponse> previewOfAllChats = new ArrayList<>();

        for (Chat chat: allChatsOfRequestingUser) {
            ChatPreviewResponse chatPreviewResponse = new ChatPreviewResponse(
                    chat.getId(),
                    messageRepository.findLatestByChatId(chat.getId(), PageRequest.of(0,1)).getFirst().getText()
            );
            previewOfAllChats.add(chatPreviewResponse);
        }

        return previewOfAllChats;
    }


}
