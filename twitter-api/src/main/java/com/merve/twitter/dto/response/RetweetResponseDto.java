package com.merve.twitter.dto.response;

import java.time.LocalDateTime;

public record RetweetResponseDto(Long id, Long userId, String username, Long tweetId, LocalDateTime createdAt) {
}
