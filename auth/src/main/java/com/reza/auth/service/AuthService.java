package com.reza.auth.service;

import com.reza.auth.entity.User;
import com.reza.auth.repository.UserRepository;
import com.reza.auth.util.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public User register(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username sudah terdaftar");
        }
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("pelanggan"); // default role
        }
        return userRepository.save(user);
    }

    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Username atau password salah"));

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Username atau password salah");
        }

        return jwtUtil.generateToken(user.getUsername(), user.getRole());
    }
}
