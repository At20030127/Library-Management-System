package com.example.library_management_system.service;



import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.NameRequest;
import com.example.library_management_system.dto.NameResponse;
import com.example.library_management_system.entity.Author;
import com.example.library_management_system.repository.AuthorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    @Transactional
    public NameResponse create(NameRequest request) {
        Author author = new Author();
        author.setName(request.name().trim());
        author = authorRepository.save(author);
        return new NameResponse(author.getId(), author.getName());
    }

    @Transactional(readOnly = true)
    public List<NameResponse> findAll() {
        return authorRepository.findAll().stream()
                .map(a -> new NameResponse(a.getId(), a.getName()))
                .toList();
    }
    
 // Update Author
    @Transactional
    public NameResponse update(Long id, NameRequest request) {

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));

        author.setName(request.name().trim());

        author = authorRepository.save(author);

        return new NameResponse(author.getId(), author.getName());
    }
    
    
    
 // Delete Author
    @Transactional
    public void delete(Long id) {

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));

        authorRepository.delete(author);
    }
}
