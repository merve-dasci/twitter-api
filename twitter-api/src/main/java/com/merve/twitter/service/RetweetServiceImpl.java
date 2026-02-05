package com.merve.twitter.service;

import com.merve.twitter.dto.request.RetweetRequestDto;
import com.merve.twitter.dto.response.RetweetResponseDto;
import com.merve.twitter.entity.Retweet;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.RetweetException;
import com.merve.twitter.exception.TweetException;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.mapper.RetweetMapper;
import com.merve.twitter.repository.RetweetRepository;
import com.merve.twitter.repository.TweetRepository;
import com.merve.twitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RetweetServiceImpl implements RetweetService {

    private final RetweetRepository retweetRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final RetweetMapper retweetMapper;

    private User getCurrentUser(String principalName) {
        return userRepository.findByEmail(principalName)
                .orElseThrow(() -> new UserException("User bulunamadı", HttpStatus.NOT_FOUND));
    }

    @Override
    public RetweetResponseDto retweet(RetweetRequestDto dto, String principalName) {

        User currentUser = getCurrentUser(principalName);

        Tweet tweet = tweetRepository.findById(dto.tweetId())
                .orElseThrow(() -> new TweetException("tweet bulunamadı, id: " + dto.tweetId(), HttpStatus.NOT_FOUND));

        if (retweetRepository.findByUser_IdAndTweet_Id(currentUser.getId(), tweet.getId()).isPresent()) {
            throw new RetweetException("bu tweet zaten retweet edilmiş.", HttpStatus.CONFLICT);
        }

        Retweet retweet = retweetMapper.toEntity(dto, currentUser, tweet);
        retweet = retweetRepository.save(retweet);

        return retweetMapper.toResponseDto(retweet);
    }

    @Override
    public void delete(Long retweetId, String principalName) {

        Retweet retweet = retweetRepository.findById(retweetId)
                .orElseThrow(() -> new RetweetException("retweet bulunamadı, id: " + retweetId, HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser(principalName);

        if (!retweet.getUser().getId().equals(currentUser.getId())) {
            throw new RetweetException("sadece retweet sahibi silebilir.", HttpStatus.FORBIDDEN);
        }

        retweetRepository.delete(retweet);
    }

    @Override
    public RetweetResponseDto findByUserAndTweet(String principalName, Long tweetId) {

        User currentUser = getCurrentUser(principalName);

        Retweet r = retweetRepository.findByUser_IdAndTweet_Id(currentUser.getId(), tweetId)
                .orElseThrow(() -> new RetweetException("retweet bulunamadı", HttpStatus.NOT_FOUND));

        return retweetMapper.toResponseDto(r);
    }
}
