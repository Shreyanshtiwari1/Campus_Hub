package com.example.club.service;

import com.example.club.entity.User;
import com.example.club.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder; // Add this line at the top

    public void registerUser(User user) {

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // Logic: Check if it's a Faculty member
        if ("FACULTY".equals(user.getRole())) {
            if (user.getFacultyUniqueId() == null || user.getFacultyUniqueId().isEmpty()) {
                throw new RuntimeException("Faculty Unique ID is required for Faculty registration!");
            }
        }

        // Save the user to the database
        userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}