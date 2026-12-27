package com.anvesh.service;

import com.anvesh.dto.registerrequest;
import com.anvesh.dto.userresponse;
import com.anvesh.entity.user;
import com.anvesh.repository.userrpo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class userservice {

    private final userrpo userrpo;
    private final PasswordEncoder passwordEncoder;

    public userservice(
            userrpo userrpo,
            PasswordEncoder passwordEncoder){
        this.userrpo=userrpo;
        this.passwordEncoder=passwordEncoder;
    }

    @Transactional
    public userresponse registeruser(registerrequest request, String assignedRole){

        String email=request.getEmail().trim().toLowerCase(Locale.ROOT);

        if(userrpo.existsByEmail(email)){
            throw new IllegalArgumentException("Email already registered");
        }

        if(!List.of(
                "PLATFORM_ADMIN",
                "SCHOOL_ADMIN",
                "TEACHER",
                "STUDENT",
                "USER"
        ).contains(assignedRole)){
            throw new IllegalArgumentException("Invalid user role");
        }

        user newUser = new user();
        newUser.setFullName(request.getFullName().trim());
        newUser.setEmail(email);

        newUser.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        newUser.setRole(assignedRole);
        user savedUser = userrpo.save(newUser);
        return new userresponse(savedUser);
    }

    @Transactional(readOnly = true)
    public userresponse getUserById(Long id) {
        user existingUser = userrpo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return new userresponse(existingUser);

    }

}
