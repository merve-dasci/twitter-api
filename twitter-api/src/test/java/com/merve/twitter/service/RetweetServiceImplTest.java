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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetweetServiceImplTest {

    @Mock private RetweetRepository retweetRepository;
    @Mock private UserRepository userRepository;
    @Mock private TweetRepository tweetRepository;
    @Mock private RetweetMapper retweetMapper;

    @InjectMocks
    private RetweetServiceImpl retweetService;

    private User user;
    private Tweet tweet;
    private Retweet retweet;
    private RetweetRequestDto requestDto;
    private RetweetResponseDto responseDto;

    private final String principal = "merve@test.com";

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("merve");
        user.setEmail(principal);

        tweet = new Tweet();
        tweet.setId(10L);

        retweet = new Retweet();
        retweet.setId(100L);
        retweet.setUser(user);
        retweet.setTweet(tweet);

        requestDto = new RetweetRequestDto(999L, 10L); // userId ignore olabilir
        responseDto = new RetweetResponseDto(100L, 1L, "merve", 10L, LocalDateTime.now());
    }

    @Test
    void retweetSuccess() {
        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(user));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(retweetRepository.findByUser_IdAndTweet_Id(1L, 10L)).thenReturn(Optional.empty());

        when(retweetMapper.toEntity(requestDto, user, tweet)).thenReturn(retweet);
        when(retweetRepository.save(any(Retweet.class))).thenReturn(retweet);
        when(retweetMapper.toResponseDto(retweet)).thenReturn(responseDto);

        RetweetResponseDto result = retweetService.retweet(requestDto, principal);

        assertNotNull(result);
        assertEquals(100L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("merve", result.username());
        assertEquals(10L, result.tweetId());

        verify(retweetRepository).save(any(Retweet.class));
    }

    @Test
    void retweetUserNotFoundThrowsException() {
        when(userRepository.findByEmail(principal)).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> retweetService.retweet(requestDto, principal));
        verify(retweetRepository, never()).save(any());
    }

    @Test
    void retweetTweetNotFoundThrowsException() {
        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(user));
        when(tweetRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(TweetException.class, () -> retweetService.retweet(requestDto, principal));
        verify(retweetRepository, never()).save(any());
    }

    @Test
    void retweetAlreadyRetweetedThrowsException() {
        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(user));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(retweetRepository.findByUser_IdAndTweet_Id(1L, 10L)).thenReturn(Optional.of(retweet));

        assertThrows(RetweetException.class, () -> retweetService.retweet(requestDto, principal));
        verify(retweetRepository, never()).save(any());
    }

    @Test
    void deleteSuccess() {
        Long retweetId = 100L;

        when(retweetRepository.findById(retweetId)).thenReturn(Optional.of(retweet));
        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(user)); // owner

        assertDoesNotThrow(() -> retweetService.delete(retweetId, principal));
        verify(retweetRepository).delete(retweet);
    }

    @Test
    void deleteForbiddenThrowsException() {
        Long retweetId = 100L;

        when(retweetRepository.findById(retweetId)).thenReturn(Optional.of(retweet));

        // current user different
        User other = new User();
        other.setId(999L);
        other.setEmail("other@test.com");
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));

        assertThrows(RetweetException.class, () -> retweetService.delete(retweetId, "other@test.com"));
        verify(retweetRepository, never()).delete(any());
    }

    @Test
    void deleteNotFoundThrowsException() {
        Long retweetId = 999L;

        when(retweetRepository.findById(retweetId)).thenReturn(Optional.empty());

        assertThrows(RetweetException.class, () -> retweetService.delete(retweetId, principal));
        verify(retweetRepository, never()).delete(any());
    }
}
