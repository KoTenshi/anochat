package com.example.anochat.user;

import com.example.anochat.DTO.requests.CreateOrLoginUserRequest;
import com.example.anochat.DTO.responses.FriendCodeResponse;
import com.example.anochat.DTO.responses.UserResponse;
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

    @GetMapping ("/friendCode")
    public FriendCodeResponse createFriendCode(Principal principal){
        var requestingUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        return userService.createFriendCode(requestingUser);
    }

    @PostMapping
    public UserResponse createUser(@RequestBody CreateOrLoginUserRequest request){
        return userService.createUser(request);
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable("id") UUID id) {
        return userService.getUserById(id);
    }
}
