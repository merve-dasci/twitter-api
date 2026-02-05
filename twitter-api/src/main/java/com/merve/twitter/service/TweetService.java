package com.merve.twitter.service;

import com.merve.twitter.dto.request.TweetPatchRequestDto;
import com.merve.twitter.dto.request.TweetRequestDto;
import com.merve.twitter.dto.response.TweetResponseDto;

import java.util.List;

public interface TweetService {

    TweetResponseDto create(TweetRequestDto tweetRequestDto, String principalName);


    TweetResponseDto findById(Long id);

    List<TweetResponseDto> findByUserId(Long userId);


    TweetResponseDto update(Long id, String principalName, TweetPatchRequestDto tweetPatchRequestDto);

    void delete(Long id, String principalName);

    List<TweetResponseDto> findAll();
}
