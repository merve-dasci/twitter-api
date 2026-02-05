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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TweetServiceImplTest {

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TweetMapper tweetMapper;

    @InjectMocks
    private TweetServiceImpl tweetService;

    private User user(Long id, String username, String email) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setEmail(email);
        return u;
    }

    private Tweet tweet(Long id, User u, String content) {
        Tweet t = new Tweet();
        t.setId(id);
        t.setUser(u);
        t.setContent(content);
        return t;
    }

    @Test
    void createSuccess() {
        TweetRequestDto req = new TweetRequestDto("ilk tweet");
        User u = user(1L, "merve", "merve@test.com");

        Tweet saved = tweet(10L, u, "ilk tweet");

        TweetResponseDto resp = new TweetResponseDto(
                10L, "ilk tweet", 1L, "merve", LocalDateTime.now(), null
        );

        when(userRepository.findByEmail("merve@test.com")).thenReturn(Optional.of(u));
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(inv -> {
            Tweet t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });
        when(tweetMapper.toResponseDto(any(Tweet.class))).thenReturn(resp);

        TweetResponseDto result = tweetService.create(req, "merve@test.com");

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("ilk tweet", result.content());
        assertEquals(1L, result.userId());
        assertEquals("merve", result.username());

        verify(userRepository).findByEmail("merve@test.com");
        verify(tweetRepository).save(any(Tweet.class));
        verify(tweetMapper).toResponseDto(any(Tweet.class));
    }


    @Test
    void createUserNotFoundThrowsException() {
        TweetRequestDto req = new TweetRequestDto("x");

        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        UserException ex = assertThrows(UserException.class, () -> tweetService.create(req, "missing@test.com"));
        assertEquals("User bulunamadı", ex.getMessage());

        verify(userRepository).findByEmail("missing@test.com");
        verifyNoInteractions(tweetRepository);
    }


    @Test
    void findByIdSuccess() {
        User u = user(1L, "merve", "merve@test.com");
        Tweet t = tweet(5L, u, "hello");

        TweetResponseDto resp = new TweetResponseDto(
                5L, "hello", 1L, "merve", LocalDateTime.now(), null
        );

        when(tweetRepository.findById(5L)).thenReturn(Optional.of(t));
        when(tweetMapper.toResponseDto(t)).thenReturn(resp);

        TweetResponseDto result = tweetService.findById(5L);

        assertEquals(5L, result.id());
        assertEquals("hello", result.content());

        verify(tweetRepository).findById(5L);
        verify(tweetMapper).toResponseDto(t);
    }

    @Test
    void findByIdNotFoundThrowsException() {
        when(tweetRepository.findById(123L)).thenReturn(Optional.empty());

        TweetException ex = assertThrows(TweetException.class, () -> tweetService.findById(123L));
        assertEquals("Tweet bulunamadı", ex.getMessage());

        verify(tweetRepository).findById(123L);
    }

    @Test
    void findByUserIdSuccess() {
        User u = user(1L, "merve", "merve@test.com");
        Tweet t1 = tweet(1L, u, "a");
        Tweet t2 = tweet(2L, u, "b");

        TweetResponseDto r1 = new TweetResponseDto(1L, "a", 1L, "merve", LocalDateTime.now(), null);
        TweetResponseDto r2 = new TweetResponseDto(2L, "b", 1L, "merve", LocalDateTime.now(), null);

        when(tweetRepository.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(t1, t2));
        when(tweetMapper.toResponseDto(t1)).thenReturn(r1);
        when(tweetMapper.toResponseDto(t2)).thenReturn(r2);

        List<TweetResponseDto> list = tweetService.findByUserId(1L);

        assertEquals(2, list.size());
        assertEquals(1L, list.get(0).id());
        assertEquals(2L, list.get(1).id());

        verify(tweetRepository).findByUser_IdOrderByCreatedAtDesc(1L);
    }

    @Test
    void updateNotOwnerThrowsForbidden() {
        User owner = user(1L, "merve", "owner@test.com");
        Tweet t = tweet(10L, owner, "old");

        User other = user(2L, "x", "other@test.com");

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));

        TweetException ex = assertThrows(
                TweetException.class,
                () -> tweetService.update(10L, "other@test.com", new TweetPatchRequestDto("new"))
        );

        assertEquals("Sadece tweet sahibi güncelleyebilir.", ex.getMessage());

        verify(tweetRepository).findById(10L);
        verify(userRepository).findByEmail("other@test.com");
        verify(tweetMapper, never()).updateEntity(any(), any());
        verify(tweetRepository, never()).save(any());
    }

    @Test
    void updateSuccess() {
        User owner = user(1L, "merve", "merve@test.com");
        Tweet t = tweet(10L, owner, "old");

        TweetPatchRequestDto patch = new TweetPatchRequestDto("new");

        TweetResponseDto resp = new TweetResponseDto(
                10L, "new", 1L, "merve", LocalDateTime.now(), LocalDateTime.now()
        );

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("merve@test.com")).thenReturn(Optional.of(owner));
        when(tweetRepository.save(t)).thenReturn(t);
        when(tweetMapper.toResponseDto(t)).thenReturn(resp);

        TweetResponseDto result = tweetService.update(10L, "merve@test.com", patch);

        assertEquals(10L, result.id());
        assertEquals("new", result.content());

        verify(tweetRepository).findById(10L);
        verify(userRepository).findByEmail("merve@test.com");
        verify(tweetMapper).updateEntity(t, patch);
        verify(tweetRepository).save(t);
        verify(tweetMapper).toResponseDto(t);
    }

    @Test
    void deleteNotOwnerThrowsForbidden() {
        User owner = user(1L, "merve", "owner@test.com");
        Tweet t = tweet(10L, owner, "x");

        User other = user(2L, "x", "other@test.com");

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));

        TweetException ex = assertThrows(
                TweetException.class,
                () -> tweetService.delete(10L, "other@test.com")
        );

        assertEquals("Sadece tweet sahibi silebilir.", ex.getMessage());

        verify(tweetRepository).findById(10L);
        verify(userRepository).findByEmail("other@test.com");
        verify(tweetRepository, never()).delete(any());
    }

    @Test
    void deleteSuccess() {
        User owner = user(1L, "merve", "merve@test.com");
        Tweet t = tweet(10L, owner, "x");

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("merve@test.com")).thenReturn(Optional.of(owner));

        assertDoesNotThrow(() -> tweetService.delete(10L, "merve@test.com"));

        verify(tweetRepository).findById(10L);
        verify(userRepository).findByEmail("merve@test.com");
        verify(tweetRepository).delete(t);
    }
}
