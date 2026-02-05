package com.merve.twitter.service;

import com.merve.twitter.dto.request.TweetPatchRequestDto;
import com.merve.twitter.dto.request.TweetRequestDto;
import com.merve.twitter.dto.response.TweetResponseDto;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.TweetException;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.mapper.TweetMapper;
import com.merve.twitter.repository.TweetRepository;
import com.merve.twitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final TweetMapper tweetMapper;

    @Override
    public TweetResponseDto create(TweetRequestDto tweetRequestDto, String principalName) {

        User currentUser = userRepository.findByEmail(principalName)
                .orElseThrow(() -> new UserException("User bulunamadı", HttpStatus.NOT_FOUND));

        Tweet tweet = new Tweet();
        tweet.setContent(tweetRequestDto.content());
        tweet.setUser(currentUser);

        tweet = tweetRepository.save(tweet);
        return tweetMapper.toResponseDto(tweet);
    }
    @Override
    public TweetResponseDto findById(Long id) {

        Optional<Tweet> optionalTweet = tweetRepository.findById(id);

        if (optionalTweet.isPresent())
            return tweetMapper.toResponseDto(optionalTweet.get());

        throw new TweetException("Tweet bulunamadı", HttpStatus.NOT_FOUND);
    }
    @Override
    public List<TweetResponseDto> findByUserId(Long userId) {
        return tweetRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(tweetMapper::toResponseDto)
                .toList();
    }

    private User getCurrentUser(String principalName) {

        return userRepository.findByEmail(principalName)
                .orElseThrow(() -> new UserException("User bulunamadı", HttpStatus.NOT_FOUND));


    }
    @Override
    public TweetResponseDto update(Long id, String principalName, TweetPatchRequestDto tweetPatchRequestDto) {

        Tweet tweetToUpdate = tweetRepository
                .findById(id)
                .orElseThrow(() -> new TweetException("Tweet bulunamadı", HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser(principalName);

        if (!tweetToUpdate.getUser().getId().equals(currentUser.getId()))
            throw new TweetException("Sadece tweet sahibi güncelleyebilir.", HttpStatus.FORBIDDEN);

        tweetMapper.updateEntity(tweetToUpdate, tweetPatchRequestDto);
        tweetRepository.save(tweetToUpdate);

        return tweetMapper.toResponseDto(tweetToUpdate);
    }
    @Override
    public void delete(Long id, String principalName) {

        Tweet tweet = tweetRepository
                .findById(id)
                .orElseThrow(() -> new TweetException("Tweet bulunamadı", HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser(principalName);

        if (!tweet.getUser().getId().equals(currentUser.getId()))
            throw new TweetException("Sadece tweet sahibi silebilir.", HttpStatus.FORBIDDEN);

        tweetRepository.delete(tweet);
    }
    @Override
    public List<TweetResponseDto> findAll() {
        return tweetRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(tweet -> tweetMapper.toResponseDto(tweet))//.map(tweetMapper::toResponseDto) şeklinde de yazabilirizz
                .toList();
    }
}
