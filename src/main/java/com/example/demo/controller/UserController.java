package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/users") // Admin quản lý users
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Admin tạo user mới
    @PostMapping("/create")
    public User createUser(@RequestBody User user) {
        return userService.register(user);
    }

    // Lấy danh sách tất cả users
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}
