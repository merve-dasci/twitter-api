package com.merve.twitter.service;

import com.merve.twitter.dto.request.LoginRequestDto;
import com.merve.twitter.dto.request.RegisterRequestDto;
import com.merve.twitter.dto.response.LoginResponseDto;
import com.merve.twitter.dto.response.RegisterResponseDto;

public interface AuthService {
    RegisterResponseDto register(RegisterRequestDto registerRequestDto);
    LoginResponseDto login(LoginRequestDto dto);
}
