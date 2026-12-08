package com.example.library_management_system.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.FineResponse;
import com.example.library_management_system.entity.Fine;
import com.example.library_management_system.entity.Member;
import com.example.library_management_system.exception.BusinessRuleException;
import com.example.library_management_system.exception.ResourceNotFoundException;
import com.example.library_management_system.repository.FineRepository;
import com.example.library_management_system.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FineService {

    private final FineRepository fineRepository;
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public List<FineResponse> findByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
        return fineRepository.findByBorrowRecord_Member_Id(memberId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FineResponse pay(Long id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found with id " + id));
        if (fine.isPaid()) {
            throw new BusinessRuleException("This fine is already paid");
        }
        fine.setPaid(true);
        return toResponse(fineRepository.save(fine));
    }

    private FineResponse toResponse(Fine f) {
        Member m = f.getBorrowRecord().getMember();
        return new FineResponse(f.getId(), f.getBorrowRecord().getId(),
                m.getId(), m.getName(), f.getAmount(), f.isPaid());
    }
}