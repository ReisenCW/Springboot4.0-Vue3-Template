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

    @PostMapping("/register-email-send")
    public RestBean<String> registerEmailSend(@Email @RequestParam("email") String email, HttpSession session) {
        String res = authorizationService.sendValidationEmail(email, session.getId(), false);
        if(res == null) {
            return RestBean.success("邮件已发送");
        } else {
            return RestBean.failure(400, res);
        }
    }

    @PostMapping("/reset-email-send")
    public RestBean<String> resetEmailSend(@Email @RequestParam("email") String email, HttpSession session) {
        String res = authorizationService.sendValidationEmail(email, session.getId(), true);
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
    
    @PostMapping("/reset-email-validate")
    public RestBean<String> resetEmailValidate(
            @Email @RequestParam("email") String email,
            @Length(min = 6, max = 6) @RequestParam("verifyCode") String verifyCode,
            HttpSession session
    ) {
        String res = authorizationService.validateEmailOnly(email, verifyCode, session.getId());
        if(res == null) {
            session.setAttribute("reset-password-email", email);
            return RestBean.success("验证成功");
        } else {
            return RestBean.failure(400, res);
        }
    }

    @PostMapping("/reset")
    public RestBean<String> resetPassword(
            @Length(min = 6, max = 16) @RequestParam("password") String password,
            HttpSession session
    ) {
        String email = session.getAttribute("reset-password-email").toString();
        if(email == null) {
            return RestBean.failure(401, "请先进行邮箱验证");
        } else if(authorizationService.resetPassword(email, password)) {
            session.removeAttribute("reset-password-email");
            return RestBean.success("密码重置成功");
        } else {
            return RestBean.failure(500, "内部错误, 请联系管理员");
        }
    }
}
