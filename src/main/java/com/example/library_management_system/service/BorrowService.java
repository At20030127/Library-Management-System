package com.example.library_management_system.service;




import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.BorrowResponse;
import com.example.library_management_system.dto.IssueRequest;
import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.entity.Book;
import com.example.library_management_system.entity.BorrowRecord;
import com.example.library_management_system.entity.BorrowStatus;
import com.example.library_management_system.entity.Fine;
import com.example.library_management_system.entity.Member;
import com.example.library_management_system.entity.MemberStatus;
import com.example.library_management_system.exception.BusinessRuleException;
import com.example.library_management_system.exception.ResourceNotFoundException;
import com.example.library_management_system.repository.BookRepository;
import com.example.library_management_system.repository.BorrowRecordRepository;
import com.example.library_management_system.repository.FineRepository;
import com.example.library_management_system.repository.MemberRepository;

import java.util.Optional;

import com.example.library_management_system.entity.Reservation;
import com.example.library_management_system.entity.ReservationStatus;
import com.example.library_management_system.repository.ReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private static final int MAX_OPEN_LOANS = 3;
    private static final int LOAN_DAYS = 14;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5.00");
    private static final List<BorrowStatus> OPEN = List.of(BorrowStatus.ISSUED, BorrowStatus.OVERDUE);

    private final BorrowRecordRepository borrowRecordRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Transactional
    public BorrowResponse issue(IssueRequest request) {
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with id " + request.memberId()));
        Book book = bookRepository.findByIdForUpdate(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Book not found with id " + request.bookId()));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Member is blocked and cannot borrow books");
        }
        if (fineRepository.existsByBorrowRecord_Member_IdAndPaidFalse(member.getId())) {
            throw new BusinessRuleException("Member has unpaid fines");
        }
        if (borrowRecordRepository.countByMemberIdAndStatusIn(member.getId(), OPEN) >= MAX_OPEN_LOANS) {
            throw new BusinessRuleException("Member has reached the limit of " + MAX_OPEN_LOANS + " books");
        }
        if (borrowRecordRepository.existsByMemberIdAndBookIdAndStatusIn(member.getId(), book.getId(), OPEN)) {
            throw new BusinessRuleException("Member already has this book");
        }


        Optional<Reservation> myHold = reservationRepository.findFirstByMemberIdAndBookIdAndStatus(
                member.getId(), book.getId(), ReservationStatus.NOTIFIED);
        long heldCopies = reservationRepository.countByBookIdAndStatus(
                book.getId(), ReservationStatus.NOTIFIED);
        if (myHold.isEmpty() && book.getAvailableCopies() - heldCopies <= 0) {
            throw new BusinessRuleException("No copies are available right now. You can reserve this book");
        }

        LocalDate today = LocalDate.now();
        BorrowRecord record = new BorrowRecord();
        record.setMember(member);
        record.setBook(book);
        record.setIssueDate(today);
        record.setDueDate(today.plusDays(LOAN_DAYS));
        record.setStatus(BorrowStatus.ISSUED);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        myHold.ifPresent(r -> {
            r.setStatus(ReservationStatus.FULFILLED);
            reservationRepository.save(r);
        });

        return toResponse(borrowRecordRepository.save(record));
    }
    

    @Transactional
    public BorrowResponse returnBook(Long id) {
        BorrowRecord record = findRecord(id);
        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessRuleException("This book has already been returned");
        }

        Book book = bookRepository.findByIdForUpdate(record.getBook().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        LocalDate today = LocalDate.now();
        record.setReturnDate(today);
        record.setStatus(BorrowStatus.RETURNED);
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
       
        
        borrowRecordRepository.save(record);

        reservationService.promoteNext(book.getId());

        if (today.isAfter(record.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
            Fine fine = new Fine();
            fine.setBorrowRecord(record);
            fine.setAmount(FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays)));
            fine.setPaid(false);
            fineRepository.save(fine);
        }
        return toResponse(record);
    }

    @Transactional(readOnly = true)
    public BorrowResponse getById(Long id) {
        return toResponse(findRecord(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<BorrowResponse> findByMember(Long memberId, Pageable pageable) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
        return PageResponse.from(
                borrowRecordRepository.findByMemberId(memberId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<BorrowResponse> findOverdue(Pageable pageable) {
        return PageResponse.from(
                borrowRecordRepository.findByStatusInAndDueDateBefore(OPEN, LocalDate.now(), pageable)
                        .map(this::toResponse));
    }

    private BorrowRecord findRecord(Long id) {
        return borrowRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id " + id));
    }

    private BorrowResponse toResponse(BorrowRecord r) {
        BigDecimal fineAmount = fineRepository.findByBorrowRecord_Id(r.getId())
                .map(Fine::getAmount)
                .orElse(null);
        return new BorrowResponse(
                r.getId(),
                r.getMember().getId(),
                r.getMember().getName(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getIssueDate(),
                r.getDueDate(),
                r.getReturnDate(),
                r.getStatus(),
                fineAmount);
    }
}