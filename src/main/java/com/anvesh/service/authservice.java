package com.anvesh.service;

import com.anvesh.dto.authresponse;
import com.anvesh.dto.loginrequest;
import com.anvesh.dto.userresponse;
import com.anvesh.entity.user;
import com.anvesh.repository.userrpo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.support.SimpleTriggerContext;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class authservice {

    private final AuthenticationManager authenticationManager;
    private final userrpo userrpo;
    private final jwtservice jwtservice;

    @Value("${app.jwt.expiration-ms:900000}")private long expirationMs;

    public authservice(AuthenticationManager authenticationManager, userrpo userrpo, jwtservice jwtservice){
        this.authenticationManager=authenticationManager;
        this.userrpo=userrpo;
        this.jwtservice=jwtservice;
    }

    public authresponse login(loginrequest request){
        String email=request.getEmail().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        user existingUser= userrpo.findByEmail(email).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));

        String token=jwtservice.generateToken(existingUser);
        userresponse response=new userresponse(existingUser);
        return new authresponse(
                token,"Bearer", expirationMs/1000, response);

    }
}
