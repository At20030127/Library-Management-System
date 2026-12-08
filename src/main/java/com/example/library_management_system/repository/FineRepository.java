package com.example.library_management_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.library_management_system.entity.Fine;

public interface FineRepository extends JpaRepository<Fine, Long> {

    boolean existsByBorrowRecord_Member_IdAndPaidFalse(Long memberId);

    List<Fine> findByBorrowRecord_Member_Id(Long memberId);

    Optional<Fine> findByBorrowRecord_Id(Long borrowRecordId);
}