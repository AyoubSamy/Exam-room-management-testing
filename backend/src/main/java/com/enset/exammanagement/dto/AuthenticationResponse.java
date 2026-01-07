package com.enset.exammanagement.dto;

import com.enset.exammanagement.model.Role;

public record AuthenticationResponse(
        String token,
        Role role
) {
}
