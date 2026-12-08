package com.example.library_management_system.controller;

import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.library_management_system.dto.NameRequest;
import com.example.library_management_system.dto.NameResponse;
import com.example.library_management_system.service.AuthorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NameResponse create(@Valid @RequestBody NameRequest request) {
        return authorService.create(request);
    }

    @GetMapping
    public List<NameResponse> list() {
        return authorService.findAll();
    }
    
    
 // Update Author
    @PutMapping("/{id}")
    public NameResponse update(
            @PathVariable Long id,
            @Valid @RequestBody NameRequest request) {

        return authorService.update(id, request);
    }


    // Delete Author
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        authorService.delete(id);
    }
    
}