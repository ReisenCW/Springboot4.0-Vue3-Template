package org.cw.backend.service;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface AuthorizationService extends UserDetailsService {
    String sendValidationEmail(String email, String sessionId, boolean requireAccountExist);
    String validateAndRegister(String username, String password, String email, String code, String sessionId);
    String validateEmailOnly(String email, String code, String sessionId);
    boolean resetPassword(String email, String password);
}
