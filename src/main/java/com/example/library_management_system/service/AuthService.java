package com.example.library_management_system.service;

import java.time.LocalDate;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.AuthResponse;
import com.example.library_management_system.dto.LoginRequest;
import com.example.library_management_system.dto.RegisterRequest;
import com.example.library_management_system.dto.UserResponse;
import com.example.library_management_system.entity.Member;
import com.example.library_management_system.entity.MemberStatus;
import com.example.library_management_system.entity.Role;
import com.example.library_management_system.entity.User;
import com.example.library_management_system.exception.DuplicateResourceException;
import com.example.library_management_system.repository.MemberRepository;
import com.example.library_management_system.repository.UserRepository;
import com.example.library_management_system.security.JwtService;
import com.example.library_management_system.security.UserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase();
        String email = request.email().trim();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A member with this email already exists");
        }

        Member member = new Member();
        member.setName(request.name().trim());
        member.setEmail(email);
        member.setPhone(request.phone());
        member.setMembershipDate(LocalDate.now());
        member.setStatus(MemberStatus.ACTIVE);
        member = memberRepository.save(member);

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.MEMBER);
        user.setMember(member);
        user = userRepository.save(user);

        return new UserResponse(user.getId(), user.getUsername(), user.getRole(), member.getId());
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim().toLowerCase();
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, request.password()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return new AuthResponse(jwtService.generateToken(principal), "Bearer",
                principal.getUsername(), principal.getRole(), principal.getMemberId());
    }
}