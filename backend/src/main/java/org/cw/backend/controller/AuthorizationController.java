package org.cw.backend.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Email;
import org.cw.backend.entity.RestBean;
import org.cw.backend.service.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/auth")
public class AuthorizationController {

    @Autowired
    private AuthorizationService authorizationService;

    @PostMapping("/email-validate")
    public RestBean<String> emailValidate(@Email @RequestParam("email") String email, HttpSession session) {
        if(authorizationService.sendValidationEmail(email, session.getId())) {
            return RestBean.success("邮件已发送");
        } else {
            return RestBean.failure(400, "邮件发送失败");
        }
    }
}
