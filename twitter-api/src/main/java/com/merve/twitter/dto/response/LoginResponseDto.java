package com.merve.twitter.dto.response;

public record LoginResponseDto(Long id, String username, String email, String accessToken, String message) {
}
