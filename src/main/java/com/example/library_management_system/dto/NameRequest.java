package com.example.library_management_system.dto;

import jakarta.validation.constraints.NotBlank;

public record NameRequest(@NotBlank(message = "Name is required") String name) {

}
