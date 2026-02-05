package com.merve.twitter.service;

import com.merve.twitter.dto.request.LoginRequestDto;
import com.merve.twitter.dto.request.RegisterRequestDto;
import com.merve.twitter.dto.response.LoginResponseDto;
import com.merve.twitter.dto.response.RegisterResponseDto;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.repository.UserRepository;
import com.merve.twitter.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResponseDto login(LoginRequestDto dto){
        User user = userRepository.findByEmail(dto.email()).orElseThrow(() -> new UserException("Email veya şifre hatalı", HttpStatus.UNAUTHORIZED));
        if(!passwordEncoder.matches(dto.password(), user.getPassword()))
            throw new UserException("Email veya şifre hatalı", HttpStatus.UNAUTHORIZED);
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), List.of(new SimpleGrantedAuthority("ROLE_USER")));
        String accessToken = jwtService.generateToken(userDetails);
        return new LoginResponseDto(user.getId(), user.getUsername(), user.getEmail(), accessToken, "Login başarılı");
    }

    @Override
    public RegisterResponseDto register(RegisterRequestDto dto) {
        if (userRepository.findByEmail(dto.email()).isPresent())
            throw new UserException("email zaten kayıtlı", HttpStatus.CONFLICT);
        if (userRepository.findByUsername(dto.username()).isPresent())
            throw new UserException("username zaten kayıtlı", HttpStatus.CONFLICT);

        User user = new User();
        user.setUsername(dto.username());
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));
        userRepository.save(user);
        return new RegisterResponseDto(dto.email(), "Kullanıcı başarıyla kaydedildi");
    }

}
