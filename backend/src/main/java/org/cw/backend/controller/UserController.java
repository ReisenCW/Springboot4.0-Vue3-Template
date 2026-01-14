package org.cw.backend.controller;

import org.cw.backend.entity.RestBean;
import org.cw.backend.entity.user.UserAccount;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public RestBean<UserAccount> me(@SessionAttribute("account") UserAccount account) {
        return RestBean.success(account);
    }
}
