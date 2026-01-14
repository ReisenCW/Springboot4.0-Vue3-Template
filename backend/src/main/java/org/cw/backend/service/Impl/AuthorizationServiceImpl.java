package org.cw.backend.service.Impl;

import org.cw.backend.entity.auth.Account;
import org.cw.backend.mapper.AccountMapper;
import org.cw.backend.service.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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

    @Lazy
    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder;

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
     * 1. 生成对应验证码
     * 2. 将 <email, 验证码> 存入 Redis(过期时间2min)
     * 3. 发送验证码
     * 4. 如果发送失败，删除Redis中对应值
     */
    @Override
    public String sendValidationEmail(String email, String sessionId, boolean requireAccountExist) {
        String key = getRedisKey(sessionId, email, requireAccountExist);
        // 如果key已存在，且剩余时间大于60s，则拒绝发送
        Long expire = redisTemplate.getExpire(key);
        if (expire != null && expire > 60) {
            return "请求频繁, 请稍后再试";
        }
        Account account = accountMapper.findAccountByNameOrEmail(email);
        if(requireAccountExist && account == null) {
            return "该邮箱未注册";
        }
        if(!requireAccountExist && account != null) {
            return "此邮箱已被注册";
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
            return null;
        } catch (MailException e) {
            e.printStackTrace();
            return "邮件发送失败, 请联系管理员";
        }
    }

    /**
     * 1. 判断用户名是否存在
     * 2. 从Redis获取验证码并校验
     * 3. 密码加密
     * 4. 创建用户
     * 5. 若成功则从Redis中删除验证码
     */
    @Override
    public String validateAndRegister(String username, String password, String email, String code, String sessionId) {
        Account account = accountMapper.findAccountByNameOrEmail(username);
        if(account != null) {
            return "该用户已存在";
        }
        String key = getRedisKey(sessionId, email, false);
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String s = redisTemplate.opsForValue().get(key);
            if(s == null) return "验证码已失效, 请重新发送";
            if (s.equals(code)) {
                password = bCryptPasswordEncoder.encode(password);
                if(accountMapper.createAccount(username, email, password) > 0) {
                    redisTemplate.delete(key);
                    return null;
                } else {
                    return "内部错误";
                }
            } else {
                return "验证码错误";
            }
        } else {
            return "请先发送验证码";
        }
    }

    /**
     * 1. 从Redis获取验证码并校验
     * 2. 若成功则从Redis中删除验证码
     */
    @Override
    public String validateEmailOnly(String email, String code, String sessionId) {
        String key = getRedisKey(sessionId, email, true);
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String s = redisTemplate.opsForValue().get(key);
            if(s == null) return "验证码已失效, 请重新发送";
            if (s.equals(code)) {
                redisTemplate.delete(key);
                return null;
            } else {
                return "验证码错误";
            }
        } else {
            return "请先发送验证码";
        }
    }

    /**
     * 1. 密码加密
     * 2. 更新密码
     */
    @Override
    public boolean resetPassword(String email, String password) {
        password = bCryptPasswordEncoder.encode(password);
        return accountMapper.resetPassword(email, password) > 0;
    }

    /**
     * @param requireAccountExist 是否要求账号已存在(重置密码时为true, 注册时为false)
     * @return 生成Redis存储Key, 用于标识验证码
     */
    private String getRedisKey(String sessionId, String email, boolean requireAccountExist) {
        return "s:" + sessionId + "_e:" + email + "_:" + requireAccountExist;
    }
}
