package com.example.library_management_system.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.library_management_system.dto.FineResponse;
import com.example.library_management_system.security.UserPrincipal;
import com.example.library_management_system.service.FineService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/fines")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    @GetMapping("/member/{memberId}")
    public List<FineResponse> byMember(@PathVariable Long memberId) {
        return fineService.findByMember(memberId);
    }

    @PutMapping("/{id}/pay")
    public FineResponse pay(@PathVariable Long id) {
        return fineService.pay(id);
    }
    
    @GetMapping("/my")
    public List<FineResponse> my(@AuthenticationPrincipal UserPrincipal user) {
        return fineService.findByMember(user.requireMemberId());
    }
    
}	