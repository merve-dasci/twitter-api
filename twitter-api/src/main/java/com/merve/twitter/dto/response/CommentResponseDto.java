package com.merve.twitter.dto.response;

import java.time.LocalDateTime;

public record CommentResponseDto(Long id, String content, Long userId, String username,  Long tweetId, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
