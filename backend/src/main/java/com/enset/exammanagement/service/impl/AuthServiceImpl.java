package com.enset.exammanagement.service.impl;

import com.enset.exammanagement.dto.AuthenticationRequest;
import com.enset.exammanagement.dto.AuthenticationResponse;
import com.enset.exammanagement.model.UserAccount;
import com.enset.exammanagement.repository.UserAccountRepository;
import com.enset.exammanagement.security.jwt.JwtTokenProvider;
import com.enset.exammanagement.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserAccountRepository userRepository;

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        UserAccount user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        String token = jwtTokenProvider.generateToken(authentication);
        return new AuthenticationResponse(token, user.getRole());
    }
}
