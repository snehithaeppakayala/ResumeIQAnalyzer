/*package com.Saihitesh.ResumeAnalyzer.UserFolder.JwtSecurity;

import com.Saihitesh.ResumeAnalyzer.UserFolder.User;
import com.Saihitesh.ResumeAnalyzer.UserFolder.UserRepository;
import jakarta.persistence.Column;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerDetailsService implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User isUser =userRepository.findByUsername(username)
                .orElseThrow(()->new RuntimeException("Username does not Exists"));
        return new org.springframework.security.core.userdetails.User(isUser.getUsername(),isUser.getPassword(), List.of());
    }
}
*/