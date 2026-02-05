package com.merve.twitter.service;

import com.merve.twitter.dto.request.RetweetRequestDto;
import com.merve.twitter.dto.response.RetweetResponseDto;
public interface RetweetService {

    RetweetResponseDto retweet(RetweetRequestDto dto, String principalName);

    void delete(Long retweetId, String principalName);

    RetweetResponseDto findByUserAndTweet(String principalName, Long tweetId);
}