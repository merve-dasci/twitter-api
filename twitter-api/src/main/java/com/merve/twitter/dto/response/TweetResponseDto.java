package com.merve.twitter.dto.response;

import java.time.LocalDateTime;

public record TweetResponseDto(Long id, String content, Long userId, String username, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
