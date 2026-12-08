package com.example.library_management_system.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.dto.ReservationRequest;
import com.example.library_management_system.dto.ReservationResponse;
import com.example.library_management_system.entity.Book;
import com.example.library_management_system.entity.BorrowStatus;
import com.example.library_management_system.entity.Member;
import com.example.library_management_system.entity.MemberStatus;
import com.example.library_management_system.entity.Reservation;
import com.example.library_management_system.entity.ReservationStatus;
import com.example.library_management_system.exception.BusinessRuleException;
import com.example.library_management_system.exception.ResourceNotFoundException;
import com.example.library_management_system.repository.BookRepository;
import com.example.library_management_system.repository.BorrowRecordRepository;
import com.example.library_management_system.repository.MemberRepository;
import com.example.library_management_system.repository.ReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final List<ReservationStatus> ACTIVE =
            List.of(ReservationStatus.PENDING, ReservationStatus.NOTIFIED);
    private static final List<BorrowStatus> OPEN =
            List.of(BorrowStatus.ISSUED, BorrowStatus.OVERDUE);

    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    @Transactional
    public ReservationResponse reserve(ReservationRequest request) {
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with id " + request.memberId()));
        Book book = bookRepository.findByIdForUpdate(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Book not found with id " + request.bookId()));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Member is blocked and cannot reserve books");
        }
        if (borrowRecordRepository.existsByMemberIdAndBookIdAndStatusIn(
                member.getId(), book.getId(), OPEN)) {
            throw new BusinessRuleException("Member already has this book");
        }
        if (reservationRepository.existsByMemberIdAndBookIdAndStatusIn(
                member.getId(), book.getId(), ACTIVE)) {
            throw new BusinessRuleException("Member has already reserved this book");
        }

        long held = reservationRepository.countByBookIdAndStatus(book.getId(), ReservationStatus.NOTIFIED);
        if (book.getAvailableCopies() - held > 0) {
            throw new BusinessRuleException("Copies are available. Borrow the book instead of reserving it");
        }

        Reservation reservation = new Reservation();
        reservation.setMember(member);
        reservation.setBook(book);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.PENDING);
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
        if (!ACTIVE.contains(reservation.getStatus())) {
            throw new BusinessRuleException("Only pending or notified reservations can be cancelled");
        }

        Long bookId = reservation.getBook().getId();
        bookRepository.findByIdForUpdate(bookId);   // lock the book row

        boolean wasNotified = reservation.getStatus() == ReservationStatus.NOTIFIED;
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        if (wasNotified) {
            promoteNext(bookId);   // pass the held copy to the next person
        }
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> findByMember(Long memberId, Pageable pageable) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
        return PageResponse.from(
                reservationRepository.findByMemberId(memberId, pageable).map(this::toResponse));
    }

    /**
     * If a copy is free (not held for someone already notified), notify the
     * first person waiting. Call it inside a transaction that has the book locked.
     */
    @Transactional
    public void promoteNext(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + bookId));
        long held = reservationRepository.countByBookIdAndStatus(bookId, ReservationStatus.NOTIFIED);
        if (book.getAvailableCopies() - held <= 0) {
            return;
        }
        reservationRepository
                .findFirstByBookIdAndStatusOrderByReservedAtAsc(bookId, ReservationStatus.PENDING)
                .ifPresent(r -> {
                    r.setStatus(ReservationStatus.NOTIFIED);
                    r.setNotifiedAt(LocalDateTime.now());
                    reservationRepository.save(r);
                });
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getMember().getId(),
                r.getMember().getName(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getReservedAt(),
                r.getNotifiedAt(),
                r.getStatus());
    }
    
    @Transactional
    public ReservationResponse cancelOwn(Long id, Long memberId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
        if (!reservation.getMember().getId().equals(memberId)) {
            throw new ResourceNotFoundException("Reservation not found with id " + id);
        }
        return cancel(id);
    }
    
}