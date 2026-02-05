package com.merve.twitter.controller;

import com.merve.twitter.dto.request.LoginRequestDto;
import com.merve.twitter.dto.request.RegisterRequestDto;
import com.merve.twitter.dto.response.LoginResponseDto;
import com.merve.twitter.dto.response.RegisterResponseDto;
import com.merve.twitter.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }
    @PostMapping("/register")
    public RegisterResponseDto register(@Valid @RequestBody RegisterRequestDto dto){
        return authService.register(dto);
    }
    @PostMapping("/login")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto dto){
        return authService.login(dto);
    }
}
