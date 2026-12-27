package com.anvesh.dto;

import com.anvesh.entity.user;
import java.time.LocalDateTime;

public class userresponse {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private LocalDateTime createdAt;

    public userresponse(user user){
        this.userId=user.getUserId();
        this.fullName=user.getFullName();
        this.email=user.getEmail();
        this.role=user.getRole();
        this.createdAt=user.getCreatedAt();
    }

    public Long getUserId(){
        return userId;
    }

    public String getFullName(){
        return fullName;
    }

    public String getEmail(){
        return email;
    }

    public String getRole(){
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
