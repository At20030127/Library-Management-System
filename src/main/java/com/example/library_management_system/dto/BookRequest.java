package com.example.library_management_system.dto;

import java.util.Set;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
		 @NotBlank(message = "Title is required") String title,
	        @NotBlank(message = "ISBN is required") String isbn,
	        @NotNull(message = "Category is required") Long categoryId,
	        @NotEmpty(message = "At least one author is required") Set<Long> authorIds,
	        @NotNull(message = "Total copies is required")
	        @Min(value = 1, message = "Total copies must be at least 1") Integer totalCopies
		) {

}
