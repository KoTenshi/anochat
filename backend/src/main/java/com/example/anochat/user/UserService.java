package com.example.anochat.user;

import com.example.anochat.DTO.requests.CreateOrLoginUserRequest;
import com.example.anochat.DTO.responses.FriendCodeResponse;
import com.example.anochat.DTO.responses.UserResponse;
import com.example.anochat.Generation.StringGeneration;
import com.example.anochat.user.exceptions.UsernameAlreadyExistsException;
import com.example.anochat.user.friendcode.FriendCode;
import com.example.anochat.user.friendcode.FriendCodeRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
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

    public FriendCodeResponse getFriendCode (User requestingUser) {
        var result = friendCodeRepository.findByUser_IdAndExpiresAtAfter(requestingUser.getId(), Instant.now());

        if (result.isPresent()){
            FriendCode friendCode = result.get();
            return new FriendCodeResponse(friendCode.getCode(), friendCode.getExpiresAt(), true);
        } else {
            return new FriendCodeResponse(null, null, false);
        }
    }

    public FriendCodeResponse deleteFriendCode (User requestingUser) {
        friendCodeRepository.deleteByUser_Id(requestingUser.getId());
        return new FriendCodeResponse(null, null, false);
    }

    @Transactional
    public FriendCodeResponse createFriendCode(User requestingUser) {
        // Check for collisions while the previous code is still reserved.
        String friendCode;
        do {
            friendCode = StringGeneration.uppercaseLetterString(6);
        } while (friendCodeRepository.existsById(friendCode));

        if (friendCodeRepository.deleteByUser_Id(requestingUser.getId()) > 0) {
            // Delete before inserting to respect the unique user_id constraint.
            friendCodeRepository.flush();
        }

        Instant expiresAt = Instant.now().plus(15, ChronoUnit.MINUTES);
        FriendCode friendCodeObject = new FriendCode(friendCode, requestingUser, expiresAt);
        friendCodeRepository.save(friendCodeObject);

        return new FriendCodeResponse(friendCode, expiresAt, true);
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
