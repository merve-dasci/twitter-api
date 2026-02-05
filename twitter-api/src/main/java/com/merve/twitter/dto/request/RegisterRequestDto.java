package com.merve.twitter.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank @Size(min=3,max=30) String username,
        @NotBlank @Email @Size(max=120) String email,
        @NotBlank @Size(min=4,max=100) String password
) {}
