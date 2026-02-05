package com.merve.twitter.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequestDto(@NotNull Long userId,
        @NotNull Long tweetId,
        @NotBlank @Size(max = 280) String content
) {}
