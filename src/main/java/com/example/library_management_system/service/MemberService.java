package com.example.library_management_system.service;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.MemberRequest;
import com.example.library_management_system.dto.MemberResponse;
import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.entity.Member;
import com.example.library_management_system.entity.MemberStatus;
import com.example.library_management_system.exception.DuplicateResourceException;
import com.example.library_management_system.exception.ResourceNotFoundException;
import com.example.library_management_system.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public MemberResponse create(MemberRequest request) {
        String email = request.email().trim();
        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A member with email " + email + " already exists");
        }
        Member member = new Member();
        member.setName(request.name().trim());
        member.setEmail(email);
        member.setPhone(request.phone());
        member.setMembershipDate(LocalDate.now());
        member.setStatus(MemberStatus.ACTIVE);
        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id) {
        return toResponse(findMember(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<MemberResponse> search(String name, Pageable pageable) {
        String term = name == null ? "" : name.trim();
        return PageResponse.from(
                memberRepository.findByNameContainingIgnoreCase(term, pageable)
                        .map(this::toResponse));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = findMember(id);
        String email = request.email().trim();
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("A member with email " + email + " already exists");
        }
        member.setName(request.name().trim());
        member.setEmail(email);
        member.setPhone(request.phone());
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse updateStatus(Long id, MemberStatus status) {
        Member member = findMember(id);
        member.setStatus(status);
        return toResponse(memberRepository.save(member));
    }

    private Member findMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));
    }

    private MemberResponse toResponse(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getMembershipDate(), m.getStatus());
    }
}