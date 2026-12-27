package com.anvesh.service;

import com.anvesh.entity.user;
import com.anvesh.repository.userrpo;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class customuserdetailsservice implements UserDetailsService{

    private final userrpo userrpo;

    public customuserdetailsservice(userrpo userrpo){
        this.userrpo=userrpo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{

        user existingUser=userrpo.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));

        return User.withUsername(existingUser.getEmail()).password(existingUser.getPasswordHash()).authorities("ROLE_"+existingUser.getRole()).disabled(!existingUser.isEmailVerified() || !existingUser.isEnabled()).build();
    }
}
