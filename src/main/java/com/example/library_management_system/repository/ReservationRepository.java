package com.example.library_management_system.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.library_management_system.entity.Reservation;
import com.example.library_management_system.entity.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByMemberIdAndBookIdAndStatusIn(Long memberId, Long bookId,
            Collection<ReservationStatus> statuses);

    long countByBookIdAndStatus(Long bookId, ReservationStatus status);

    Optional<Reservation> findFirstByMemberIdAndBookIdAndStatus(Long memberId, Long bookId,
            ReservationStatus status);

    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservedAtAsc(Long bookId,
            ReservationStatus status);

    @EntityGraph(attributePaths = {"member", "book"})
    Page<Reservation> findByMemberId(Long memberId, Pageable pageable);
}