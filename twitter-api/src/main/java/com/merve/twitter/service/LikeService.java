package com.merve.twitter.service;

import com.merve.twitter.dto.request.LikeRequestDto;

public interface LikeService {

    void like(LikeRequestDto dto, String principalName);

    void dislike(LikeRequestDto dto, String principalName);

    long countByTweetId(Long tweetId);
}
