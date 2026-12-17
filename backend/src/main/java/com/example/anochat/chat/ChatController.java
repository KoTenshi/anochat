package com.example.anochat.chat;


import com.example.anochat.DTO.requests.CreateChatRequest;
import com.example.anochat.DTO.responses.ChatPreviewResponse;
import com.example.anochat.DTO.responses.CreateChatResponse;
import com.example.anochat.chat.exceptions.DirectChatAlreadyExistsException;
import com.example.anochat.chat.exceptions.InvalidFriendCodeException;
import com.example.anochat.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    public ChatController (ChatService chatService, UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    public record ErrorResponse(String message) {}

    @ExceptionHandler(InvalidFriendCodeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFriendCode(){
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("The provided friend-code is invalid"));
    }

    @ExceptionHandler(DirectChatAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDirectChatAlreadyExists(){
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("There is already an existing direct chat between you and the other user"));

    }

    @PostMapping("/createDirectChat")
    public CreateChatResponse createDirectChat (@RequestBody CreateChatRequest createChatRequest, Principal principal){
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return chatService.createDirectChat(requestingUser, createChatRequest.friendCode());
    }

    @GetMapping("/getPreview")
    public List<ChatPreviewResponse> getPreviewOfAllChats (Principal principal) {
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return chatService.getPreviewOfAllChats(requestingUser);
    }

}
