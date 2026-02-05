package com.merve.twitter.dto.request;

import jakarta.validation.constraints.NotNull;

public record RetweetRequestDto(
        @NotNull Long userId,
        @NotNull Long tweetId
) {}