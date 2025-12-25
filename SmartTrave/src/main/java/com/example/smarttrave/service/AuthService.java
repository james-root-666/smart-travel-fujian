package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.smarttrave.entity.User;
import com.example.smarttrave.mapper.UserMapper;
import com.example.smarttrave.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String register(String username, String password, String email) {
        User existingUser = userMapper.selectOne(
                Wrappers.lambdaQuery(User.class)
                        .eq(User::getUsername, username));

        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User existingEmail = userMapper.selectOne(
                Wrappers.lambdaQuery(User.class)
                        .eq(User::getEmail, email));

        if (existingEmail != null) {
            throw new RuntimeException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return jwtUtil.generateToken(username);
    }

    public String login(String username, String password) {
        User user = userMapper.selectOne(
                Wrappers.lambdaQuery(User.class)
                        .eq(User::getUsername, username));

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        return jwtUtil.generateToken(username);
    }

    public User getUserByUsername(String username) {
        return userMapper.selectOne(
                Wrappers.lambdaQuery(User.class)
                        .eq(User::getUsername, username));
    }
}
