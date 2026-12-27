package com.anvesh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class verifyemailrequest {

    @NotBlank
    @Size(max=100)
    private String token;

    public String getToken(){
        return token;
    }
    public void setToken(String token){
        this.token=token;
    }
}
