package com.enset.exammanagement.service;

import com.enset.exammanagement.dto.AuthenticationRequest;
import com.enset.exammanagement.dto.AuthenticationResponse;

public interface AuthService {

    AuthenticationResponse authenticate(AuthenticationRequest request);
}
