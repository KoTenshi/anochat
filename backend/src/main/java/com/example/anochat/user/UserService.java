package com.example.anochat.user;

import com.example.anochat.DTO.requests.CreateOrLoginUserRequest;
import com.example.anochat.DTO.responses.FriendCodeResponse;
import com.example.anochat.DTO.responses.UserResponse;
import com.example.anochat.Generation.StringGeneration;
import com.example.anochat.user.exceptions.UsernameAlreadyExistsException;
import com.example.anochat.user.friendcode.FriendCode;
import com.example.anochat.user.friendcode.FriendCodeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FriendCodeRepository friendCodeRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, FriendCodeRepository friendCodeRepository){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.friendCodeRepository = friendCodeRepository;
    }

    public UserResponse createUser(CreateOrLoginUserRequest request){
        if (userRepository.findByUsername(request.username()).isPresent()){
            throw new UsernameAlreadyExistsException();
        }
        User newUser = new User (request.username(), passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(newUser);
        return new UserResponse(savedUser.getId(), savedUser.getUsername());
    }

    public FriendCodeResponse createFriendCode (User requestingUser) {
        //delete a possibly existing FriendCode
        friendCodeRepository.deleteByUser_Id(requestingUser.getId());
        String friendCode = StringGeneration.uppercaseLetterString(6);

        //make sure there are no duplicate codes
        while (friendCodeRepository.existsById(friendCode)) {
            friendCode = StringGeneration.uppercaseLetterString(6);
        }

        //create and save the final FriendCode
        Instant instant = Instant.now();
        FriendCode friendCodeObject = new FriendCode(friendCode, requestingUser, instant);
        friendCodeRepository.save(friendCodeObject);

        return new FriendCodeResponse (friendCode, instant);
    }

    public User getUserById (UUID id){
        return userRepository.getReferenceById(id);
    }

    public void createInitialUser(String username, String password) {
        if (userRepository.findByUsername(username).isEmpty()) {
            createUser(new CreateOrLoginUserRequest(username, password));
        }
    }


}
