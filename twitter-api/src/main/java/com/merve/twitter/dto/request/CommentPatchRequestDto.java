package com.merve.twitter.dto.request;

import jakarta.validation.constraints.Size;

public record CommentPatchRequestDto(@Size(max = 280) String content
) {}
