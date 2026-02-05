package com.merve.twitter.service;

import com.merve.twitter.dto.request.LikeRequestDto;
import com.merve.twitter.entity.Like;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.LikeException;
import com.merve.twitter.exception.TweetException;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.mapper.LikeMapper;
import com.merve.twitter.repository.LikeRepository;
import com.merve.twitter.repository.TweetRepository;
import com.merve.twitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final LikeMapper likeMapper;

    private User getCurrentUser(String principalName) {
        return userRepository.findByEmail(principalName)
                .orElseThrow(() -> new UserException("User bulunamadı", HttpStatus.NOT_FOUND));
    }

    @Override
    public void like(LikeRequestDto dto, String principalName) {

        User currentUser = getCurrentUser(principalName);

        Tweet tweet = tweetRepository.findById(dto.tweetId())
                .orElseThrow(() -> new TweetException("Tweet bulunamadı", HttpStatus.NOT_FOUND));

        if (likeRepository.findByUser_IdAndTweet_Id(currentUser.getId(), tweet.getId()).isPresent()) {
            throw new LikeException("Bu tweet zaten like'lanmış.", HttpStatus.CONFLICT);
        }

        Like like = likeMapper.toEntity(dto, currentUser, tweet);
        likeRepository.save(like);
    }

    @Override
    public void dislike(LikeRequestDto dto, String principalName) {

        User currentUser = getCurrentUser(principalName);

        Like like = likeRepository.findByUser_IdAndTweet_Id(currentUser.getId(), dto.tweetId())
                .orElseThrow(() -> new LikeException("Dislike için önce like olmalı.", HttpStatus.BAD_REQUEST));

        likeRepository.delete(like);
    }

    @Override
    public long countByTweetId(Long tweetId) {
        return likeRepository.countByTweet_Id(tweetId);
    }
}
