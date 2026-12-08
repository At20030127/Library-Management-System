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

import com.example.library_management_system.dto.BorrowResponse;
import com.example.library_management_system.dto.IssueRequest;
import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.security.UserPrincipal;
import com.example.library_management_system.service.BorrowService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowResponse issue(@Valid @RequestBody IssueRequest request) {
        return borrowService.issue(request);
    }

    @PutMapping("/{id}/return")
    public BorrowResponse returnBook(@PathVariable Long id) {
        return borrowService.returnBook(id);
    }

    @GetMapping("/{id}")
    public BorrowResponse get(@PathVariable Long id) {
        return borrowService.getById(id);
    }

    @GetMapping("/member/{memberId}")
    public PageResponse<BorrowResponse> byMember(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return borrowService.findByMember(memberId, pageable(page, size, "issueDate", Sort.Direction.DESC));
    }

    @GetMapping("/overdue")
    public PageResponse<BorrowResponse> overdue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return borrowService.findOverdue(pageable(page, size, "dueDate", Sort.Direction.ASC));
    }

    private PageRequest pageable(int page, int size, String sortField, Sort.Direction direction) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(direction, sortField));
    }
    
    @GetMapping("/my")
    public PageResponse<BorrowResponse> my(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return borrowService.findByMember(user.requireMemberId(),
                pageable(page, size, "issueDate", Sort.Direction.DESC));
    }
    
}