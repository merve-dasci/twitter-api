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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceImplTest {

    @Mock private LikeRepository likeRepository;
    @Mock private UserRepository userRepository;
    @Mock private TweetRepository tweetRepository;
    @Mock private LikeMapper likeMapper;

    @InjectMocks
    private LikeServiceImpl likeService;

    private User user(Long id, String email) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        return u;
    }

    private Tweet tweet(Long id) {
        Tweet t = new Tweet();
        t.setId(id);
        return t;
    }

    @Test
    void likeSuccess() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(999L, 2L); // userId artık ignore edilebilir
        User currentUser = user(1L, principal);
        Tweet tw = tweet(2L);
        Like like = new Like();

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(tweetRepository.findById(2L)).thenReturn(Optional.of(tw));
        when(likeRepository.findByUser_IdAndTweet_Id(1L, 2L)).thenReturn(Optional.empty());
        when(likeMapper.toEntity(dto, currentUser, tw)).thenReturn(like);

        assertDoesNotThrow(() -> likeService.like(dto, principal));

        verify(likeRepository).save(like);
    }

    @Test
    void likeUserNotFoundThrowsException() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        when(userRepository.findByEmail(principal)).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> likeService.like(dto, principal));
        verifyNoInteractions(tweetRepository);
        verify(likeRepository, never()).save(any());
    }

    @Test
    void likeTweetNotFoundThrowsException() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(user(1L, principal)));
        when(tweetRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(TweetException.class, () -> likeService.like(dto, principal));
        verify(likeRepository, never()).save(any());
    }

    @Test
    void likeAlreadyLikedThrowsException() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        User currentUser = user(1L, principal);
        Tweet tw = tweet(2L);

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(tweetRepository.findById(2L)).thenReturn(Optional.of(tw));
        when(likeRepository.findByUser_IdAndTweet_Id(1L, 2L)).thenReturn(Optional.of(new Like()));

        assertThrows(LikeException.class, () -> likeService.like(dto, principal));
        verify(likeRepository, never()).save(any());
    }

    @Test
    void dislikeSuccess() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        User currentUser = user(1L, principal);
        Like like = new Like();

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(likeRepository.findByUser_IdAndTweet_Id(1L, 2L)).thenReturn(Optional.of(like));

        assertDoesNotThrow(() -> likeService.dislike(dto, principal));
        verify(likeRepository).delete(like);
    }

    @Test
    void dislikeWithoutLikeThrowsException() {
        String principal = "merve@test.com";
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        User currentUser = user(1L, principal);

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(likeRepository.findByUser_IdAndTweet_Id(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(LikeException.class, () -> likeService.dislike(dto, principal));
        verify(likeRepository, never()).delete(any());
    }
}
