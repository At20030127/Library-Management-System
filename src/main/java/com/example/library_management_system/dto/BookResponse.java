package com.example.library_management_system.dto;

import java.util.List;

public record BookResponse(
		 Long id,
	        String title,
	        String isbn,
	        NameResponse category,
	        List<NameResponse> authors,
	        int totalCopies,
	        int availableCopies
		) {

}
