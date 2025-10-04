package com.example.demo.service;

import com.example.demo.repository.UserRepository;
import com.example.demo.DTO.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    // Login đơn giản, không mã hóa mật khẩu
    public LoginResponse login(String username, String password) {
        // Debug để kiểm tra dữ liệu nhận được
        System.out.println("DEBUG: username received = " + username);
        System.out.println("DEBUG: password received = " + password);

        return userRepository.findByUsername(username)
                .map(user -> {
                    if (user.getPassword().equals(password)) {
                        return new LoginResponse(true, "Login successful");
                    } else {
                        return new LoginResponse(false, "Invalid password");
                    }
                })
                .orElse(new LoginResponse(false, "User not found"));
    }
}


