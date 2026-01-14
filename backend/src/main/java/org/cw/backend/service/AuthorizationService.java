package org.cw.backend.service;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface AuthorizationService extends UserDetailsService {
    public boolean sendValidationEmail(String email, String sessionId);
}
