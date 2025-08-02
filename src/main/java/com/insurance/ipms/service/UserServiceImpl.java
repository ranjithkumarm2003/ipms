package com.insurance.ipms.service;

import com.insurance.ipms.entity.Role;
import com.insurance.ipms.entity.User;
import com.insurance.ipms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

   
    public User saveUser(User user) {

        return userRepository.save(user);
    }

  
    public User registerUser(User user) {
       
        if (findByUsername(user.getUsername()).isPresent()) {
           
            throw new RuntimeException("Username '" + user.getUsername() + "' already exists.");
        }
       
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER); 
        return userRepository.save(user);
    }

   
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}