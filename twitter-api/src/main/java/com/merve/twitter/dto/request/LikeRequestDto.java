package com.merve.twitter.dto.request;

import jakarta.validation.constraints.NotNull;

public record LikeRequestDto(
        @NotNull Long userId,
        @NotNull Long tweetId
) {}
