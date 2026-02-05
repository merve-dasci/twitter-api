package com.merve.twitter.service;

import com.merve.twitter.dto.request.CommentPatchRequestDto;
import com.merve.twitter.dto.request.CommentRequestDto;
import com.merve.twitter.dto.response.CommentResponseDto;
import com.merve.twitter.entity.Comment;

import java.util.List;

public interface CommentService {

    CommentResponseDto create(CommentRequestDto dto, String principalName);

    CommentResponseDto update(Long commentId, String principalName, CommentPatchRequestDto patch);

    List<CommentResponseDto> findByTweetId(Long tweetId);

    void delete(Long commentId, String principalName);
}
