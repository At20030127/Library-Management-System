package com.example.library_management_system.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.CreateUserRequest;
import com.example.library_management_system.dto.UserResponse;
import com.example.library_management_system.entity.Role;
import com.example.library_management_system.entity.User;
import com.example.library_management_system.exception.BusinessRuleException;
import com.example.library_management_system.exception.DuplicateResourceException;
import com.example.library_management_system.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createStaff(CreateUserRequest request) {
        if (request.role() == Role.MEMBER) {
            throw new BusinessRuleException("Members register themselves. Choose ADMIN or LIBRARIAN");
        }
        String username = request.username().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already taken");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    private UserResponse toResponse(User u) {
        Long memberId = u.getMember() == null ? null : u.getMember().getId();
        return new UserResponse(u.getId(), u.getUsername(), u.getRole(), memberId);
    }
}