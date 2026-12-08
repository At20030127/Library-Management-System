package com.example.library_management_system.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.dto.ReservationRequest;
import com.example.library_management_system.dto.ReservationResponse;
import com.example.library_management_system.dto.ReserveBookRequest;
import com.example.library_management_system.entity.Role;
import com.example.library_management_system.security.UserPrincipal;
import com.example.library_management_system.service.ReservationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@AuthenticationPrincipal UserPrincipal user,
                                       @Valid @RequestBody ReserveBookRequest request) {
        return reservationService.reserve(
                new ReservationRequest(user.requireMemberId(), request.bookId()));
    }

    @PutMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id,
                                      @AuthenticationPrincipal UserPrincipal user) {
        if (user.getRole() == Role.MEMBER) {
            return reservationService.cancelOwn(id, user.requireMemberId());
        }
        return reservationService.cancel(id);
    }

    @GetMapping("/my")
    public PageResponse<ReservationResponse> my(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reservationService.findByMember(user.requireMemberId(),
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                        Sort.by(Sort.Direction.DESC, "reservedAt")));
    }

    @GetMapping("/member/{memberId}")
    public PageResponse<ReservationResponse> byMember(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reservationService.findByMember(memberId,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                        Sort.by(Sort.Direction.DESC, "reservedAt")));
    }
}