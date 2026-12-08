package com.example.library_management_system.repository;

import java.time.LocalDate;
import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.library_management_system.entity.BorrowRecord;
import com.example.library_management_system.entity.BorrowStatus;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    long countByMemberIdAndStatusIn(Long memberId, Collection<BorrowStatus> statuses);

    boolean existsByMemberIdAndBookIdAndStatusIn(Long memberId, Long bookId,
            Collection<BorrowStatus> statuses);

    @EntityGraph(attributePaths = {"member", "book"})
    Page<BorrowRecord> findByMemberId(Long memberId, Pageable pageable);

    @EntityGraph(attributePaths = {"member", "book"})
    Page<BorrowRecord> findByStatusInAndDueDateBefore(Collection<BorrowStatus> statuses,
            LocalDate date, Pageable pageable);
}