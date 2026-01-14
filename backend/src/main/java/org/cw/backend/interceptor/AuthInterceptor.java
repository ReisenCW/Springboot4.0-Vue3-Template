package org.cw.backend.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.cw.backend.entity.user.UserAccount;
import org.cw.backend.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    AccountMapper accountMapper;

    public boolean preHandle(final HttpServletRequest request, final HttpServletResponse response, final Object handler) throws Exception {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        if (authentication == null || authentication.getPrincipal().equals("anonymousUser")) {
            return true;
        }
        User user = (User) authentication.getPrincipal();
        String username = user.getUsername();
        UserAccount userAccount = accountMapper.findUserAccountByNameOrEmail(username);
        request.getSession().setAttribute("account", userAccount);
        return true;
    }
}
