package com.example.anochat.user;

import com.example.anochat.DTO.requests.CreateOrLoginUserRequest;
import com.example.anochat.DTO.responses.FriendCodeResponse;
import com.example.anochat.DTO.responses.UserResponse;
import com.example.anochat.user.exceptions.UsernameAlreadyExistsException;
import org.springframework.http.ResponseEntity;
import com.example.anochat.chat.ChatController.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository){
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUsernameAlreadyExists(){
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("There is already an account with the provided Username, please chose another name!"));
    }

    @GetMapping("/friendCode")
    public FriendCodeResponse getFriendCode (Principal principal) {
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return userService.getFriendCode(requestingUser);
    }

    @DeleteMapping("/friendCode")
    public FriendCodeResponse deleteFriendCode (Principal principal) {
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return userService.deleteFriendCode(requestingUser);
    }

    @PostMapping ("/friendCode")
    public FriendCodeResponse createFriendCode(Principal principal){
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return userService.createFriendCode(requestingUser);
    }

    @PostMapping("/createUser")
    public UserResponse createUser(@RequestBody CreateOrLoginUserRequest request){
        return userService.createUser(request);
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable("id") UUID id) {
        return userService.getUserById(id);
    }
}
