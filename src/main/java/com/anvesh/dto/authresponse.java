package com.anvesh.dto;


public class authresponse {

    private String accessToken;
    private String tokentype;
    private long expiresIn;
    private userresponse user;

    public authresponse(String accessToken, String tokentype, long expiresIn, userresponse user){
        this.accessToken=accessToken;
        this.tokentype=tokentype;
        this.expiresIn=expiresIn;
        this.user=user;
    }

    public String getAccessToken(){
        return accessToken;
    }

    public String getTokentype(){
        return tokentype;
    }

    public long getExpiresIn(){
        return expiresIn;
    }

    public userresponse getUser(){
        return user;
    }


}
