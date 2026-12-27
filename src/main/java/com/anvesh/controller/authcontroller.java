package com.anvesh.controller;

import com.anvesh.dto.authresponse;
import com.anvesh.dto.loginrequest;
import com.anvesh.service.authservice;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class authcontroller {

    private final authservice authservice;

    public authcontroller(authservice authservice){
        this.authservice=authservice;
    }

    @PostMapping("/login")
    public ResponseEntity<authresponse>login(@Valid @RequestBody loginrequest request){
        authresponse response = authservice.login(request);
        return ResponseEntity.ok(response);
    }
}
