package com.example.demo.service;
import com.example.demo.model.User;

import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Đăng ký user mới
    public User register(User user) {
        // Kiểm tra username đã tồn tại chưa
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        // Lưu trực tiếp user, không mã hóa password
        return userRepository.save(user);
    }

    // Login user
    public boolean login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        // So sánh trực tiếp password, không mã hóa
        return userOpt.isPresent() && userOpt.get().getPassword().equals(password);
    }

    // Tìm user theo username
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Lấy tất cả user
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}

