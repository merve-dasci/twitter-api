package com.merve.twitter.service;

import com.merve.twitter.dto.request.LoginRequestDto;
import com.merve.twitter.dto.request.RegisterRequestDto;
import com.merve.twitter.dto.response.LoginResponseDto;
import com.merve.twitter.dto.response.RegisterResponseDto;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private User user(Long id, String username, String email, String encodedPassword) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encodedPassword);
        return u;
    }



    @Test
    void registerSuccess() {
        RegisterRequestDto dto = new RegisterRequestDto("merve", "merve@test.com", "1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(userRepository.findByUsername(dto.username())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.password())).thenReturn("ENCODED_1234");

        RegisterResponseDto res = authService.register(dto);

        assertNotNull(res);
        assertEquals(dto.email(), res.email());
        assertEquals("Kullanıcı başarıyla kaydedildi", res.message());


        verify(userRepository).save(argThat(saved ->
                saved.getUsername().equals("merve")
                        && saved.getEmail().equals("merve@test.com")
                        && saved.getPassword().equals("ENCODED_1234")
        ));
    }

    @Test
    void registerEmailAlreadyExists_throws409() {
        RegisterRequestDto dto = new RegisterRequestDto("merve", "merve@test.com", "1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.of(user(1L, "x", dto.email(), "p")));

        UserException ex = assertThrows(UserException.class, () -> authService.register(dto));
        assertEquals("email zaten kayıtlı", ex.getMessage());
        assertEquals(HttpStatus.CONFLICT, ex.getHttpStatus());

        verify(userRepository).findByEmail(dto.email());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUsernameAlreadyExists_throws409() {
        RegisterRequestDto dto = new RegisterRequestDto("merve", "merve@test.com", "1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(userRepository.findByUsername(dto.username())).thenReturn(Optional.of(user(2L, dto.username(), "a@a.com", "p")));

        UserException ex = assertThrows(UserException.class, () -> authService.register(dto));
        assertEquals("username zaten kayıtlı", ex.getMessage());
        assertEquals(HttpStatus.CONFLICT, ex.getHttpStatus());

        verify(userRepository).findByUsername(dto.username());
        verify(userRepository, never()).save(any());
    }



    @Test
    void loginSuccess() {
        LoginRequestDto dto = new LoginRequestDto("merve@test.com", "1234");
        User dbUser = user(5L, "merve", "merve@test.com", "ENCODED_1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.of(dbUser));
        when(passwordEncoder.matches(dto.password(), dbUser.getPassword())).thenReturn(true);

        LoginResponseDto res = authService.login(dto);

        assertNotNull(res);
        assertEquals(5L, res.id());
        assertEquals("merve", res.username());
        assertEquals("merve@test.com", res.email());
        assertEquals("Login başarılı", res.message());

        verify(userRepository).findByEmail(dto.email());
        verify(passwordEncoder).matches(dto.password(), dbUser.getPassword());
    }

    @Test
    void loginEmailNotFound_throws401() {
        LoginRequestDto dto = new LoginRequestDto("missing@test.com", "1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.empty());

        UserException ex = assertThrows(UserException.class, () -> authService.login(dto));
        assertEquals("Email veya şifre hatalı", ex.getMessage());
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getHttpStatus());

        verify(userRepository).findByEmail(dto.email());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginWrongPassword_throws401() {
        LoginRequestDto dto = new LoginRequestDto("merve@test.com", "WRONG");
        User dbUser = user(5L, "merve", "merve@test.com", "ENCODED_1234");

        when(userRepository.findByEmail(dto.email())).thenReturn(Optional.of(dbUser));
        when(passwordEncoder.matches(dto.password(), dbUser.getPassword())).thenReturn(false);

        UserException ex = assertThrows(UserException.class, () -> authService.login(dto));
        assertEquals("Email veya şifre hatalı", ex.getMessage());
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getHttpStatus());

        verify(userRepository).findByEmail(dto.email());
        verify(passwordEncoder).matches(dto.password(), dbUser.getPassword());
    }
}

