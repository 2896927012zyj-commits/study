package com.study.service;

import com.study.model.User;
import com.study.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User findById(Integer id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User register(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole("USER");
        
        return userRepository.save(user);
    }

    public User createUser(String username, String password, String email, String role) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole(role != null ? role : "USER");
        
        return userRepository.save(user);
    }

    public void updateUser(Integer id, String username, String email, String role) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查用户名是否被其他用户使用
        User existingUser = userRepository.findByUsername(username);
        if (existingUser != null && !existingUser.getId().equals(id)) {
            throw new RuntimeException("用户名已被使用");
        }
        
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        userRepository.update(user);
    }

    public void updatePassword(Integer id, String newPassword) {
        userRepository.updatePassword(id, passwordEncoder.encode(newPassword));
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }
}

