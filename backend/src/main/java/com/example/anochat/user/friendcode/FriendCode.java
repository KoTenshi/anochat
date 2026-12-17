package com.example.anochat.user.friendcode;


import com.example.anochat.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "friend_code")
public class FriendCode {

    @Id
    private String code;

    @OneToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private User user;

    @Column (name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected FriendCode () {}

    public FriendCode (String code, User user, Instant expiresAt) {
        this.code = code;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    public User getUser () {
        return user;
    }

    public String getCode (){
        return code;
    }

    public Instant getExpiresAt(){
        return expiresAt;
    }

}
