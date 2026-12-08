package com.example.library_management_system.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import com.example.library_management_system.dto.BookRequest;
import com.example.library_management_system.dto.BookResponse;
import com.example.library_management_system.dto.NameResponse;
import com.example.library_management_system.dto.PageResponse;
import com.example.library_management_system.entity.Author;
import com.example.library_management_system.entity.Book;
import com.example.library_management_system.entity.Category;
import com.example.library_management_system.exception.BusinessRuleException;
import com.example.library_management_system.exception.DuplicateResourceException;
import com.example.library_management_system.exception.ResourceNotFoundException;
import com.example.library_management_system.repository.AuthorRepository;
import com.example.library_management_system.repository.BookRepository;
import com.example.library_management_system.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    

    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }
        Book book = new Book();
        book.setTitle(request.title().trim());
        book.setIsbn(isbn);
        book.setCategory(findCategory(request.categoryId()));
        book.setAuthors(findAuthors(request.authorIds()));
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.totalCopies());
        return toResponse(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return toResponse(findBook(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<BookResponse> search(String title, Pageable pageable) {
        String term = title == null ? "" : title.trim();
        return PageResponse.from(
                bookRepository.findByTitleContainingIgnoreCase(term, pageable)
                        .map(this::toResponse));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = findBook(id);
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }

        int issued = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < issued) {
            throw new BusinessRuleException(
                    "Total copies cannot be less than the " + issued + " copies currently issued");
        }

        book.setTitle(request.title().trim());
        book.setIsbn(isbn);
        book.setCategory(findCategory(request.categoryId()));
        book.setAuthors(findAuthors(request.authorIds()));
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.totalCopies() - issued);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = findBook(id);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new BusinessRuleException("Cannot delete a book while copies are issued");
        }
        bookRepository.delete(book);
    }

    // ---------- helper methods ----------

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    private Set<Author> findAuthors(Set<Long> ids) {
        List<Author> found = authorRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResourceNotFoundException("One or more authors were not found");
        }
        return new HashSet<>(found);
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(
                b.getId(),
                b.getTitle(),
                b.getIsbn(),
                new NameResponse(b.getCategory().getId(), b.getCategory().getName()),
                b.getAuthors().stream()
                        .map(a -> new NameResponse(a.getId(), a.getName()))
                        .toList(),
                b.getTotalCopies(),
                b.getAvailableCopies());
    }
}