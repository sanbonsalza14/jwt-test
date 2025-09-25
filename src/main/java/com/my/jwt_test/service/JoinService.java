package com.my.jwt_test.service;

import com.my.jwt_test.dto.JoinDTO;
import com.my.jwt_test.entity.UserEntity;
import com.my.jwt_test.entity.UserRole;
import com.my.jwt_test.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void join(JoinDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }
        UserEntity u = new UserEntity();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword())); // [ADD] BCrypt
        u.setRole(UserRole.ROLE_USER);
        userRepository.save(u);
    }
}
