package com.example.library_management_system.dto;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import jakarta.validation.constraints.NotBlank;

public record PageResponse<T>(
		 List<T> content,
	        int page,
	        int size,
	        long totalElements,
	        int totalPages
		) {
	
	   public static <T> PageResponse<T> from(Page<T> p) {
	        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(),
	                p.getTotalElements(), p.getTotalPages());
	
}

	   public static PageResponse<BookResponse> from(Optional<BookResponse> map) {
		// TODO Auto-generated method stub
		return null;
	}
}
