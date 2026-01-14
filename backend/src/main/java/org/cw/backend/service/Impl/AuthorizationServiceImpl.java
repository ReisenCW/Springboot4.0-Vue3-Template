package org.cw.backend.service.Impl;

import org.cw.backend.entity.Account;
import org.cw.backend.mapper.AccountMapper;
import org.cw.backend.service.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AuthorizationServiceImpl implements AuthorizationService {
    @Autowired
    AccountMapper accountMapper;

    @Autowired
    MailSender mailSender;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Value("${spring.mail.username}")
    private String from;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountMapper.findAccountByNameOrEmail(username);
        if (account == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        } else {
            return User
                    .withUsername(account.getUsername())
                    .password(account.getPassword())
                    .roles("user")
                    .build();
        }
    }

    /**
     * 待实现
     * 1. 生成对应验证码
     * 2. 将 <email, 验证码> 存入 Redis(过期时间2min)
     * 3. 发送验证码
     * 4. 如果发送失败，删除Redis中对应值
     */
    @Override
    public boolean sendValidationEmail(String email, String sessionId) {
        String key = "s:" + sessionId + "_e:" + email;
        // 如果key已存在，且剩余时间大于60s，则拒绝发送
        Long expire = redisTemplate.getExpire(key);
        if (expire != null && expire > 60) {
            return false;
        }

        // 6位数
        Random r = new Random();
        int code = r.nextInt(900000) + 100000;
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(from);
        mailMessage.setTo(email);
        mailMessage.setSubject("您的验证邮件");
        mailMessage.setText("验证码是：" + code);
        try {
            mailSender.send(mailMessage);
            redisTemplate.opsForValue().set(key, String.valueOf(code), 2, TimeUnit.MINUTES);
            return true;
        } catch (MailException e) {
            e.printStackTrace();
            return false;
        }
    }
}
