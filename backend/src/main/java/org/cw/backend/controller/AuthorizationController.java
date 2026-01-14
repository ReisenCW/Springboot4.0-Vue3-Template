package org.cw.backend.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import org.cw.backend.entity.RestBean;
import org.cw.backend.service.AuthorizationService;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/auth")
public class AuthorizationController {

    @Autowired
    private AuthorizationService authorizationService;

    private final String USERNAME_REGEX = "^[a-zA-Z0-9_\\u4e00-\\u9fa5]+$";

    @PostMapping("/email-validate")
    public RestBean<String> emailValidate(@Email @RequestParam("email") String email, HttpSession session) {
        String res = authorizationService.sendValidationEmail(email, session.getId());
        if(res == null) {
            return RestBean.success("邮件已发送");
        } else {
            return RestBean.failure(400, res);
        }
    }

    @PostMapping("/register")
    public RestBean<String> register(
            @Pattern(regexp=USERNAME_REGEX) @Length(min = 3, max = 16) @RequestParam("username") String username,
            @Length(min = 6, max = 16) @RequestParam("password") String password,
            @Email @RequestParam("email") String email,
            @Length(min = 6, max = 6) @RequestParam("verifyCode") String verifyCode,
            HttpSession session
    )
    {
        String res = authorizationService.validateAndRegister(username, password, email, verifyCode, session.getId());
        if(res == null) {
            return RestBean.success("注册成功");
        } else {
            return RestBean.failure(400, res);
        }
    }
}
