package org.cw.backend.config;

import com.alibaba.fastjson2.JSONObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.cw.backend.entity.RestBean;
import org.cw.backend.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.sql.DataSource;
import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Value("${spring.frontend.url}")
    private String frontendUrl;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private AccountService accountService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        try {
            http.
                    authorizeHttpRequests((requests) -> requests
                            .requestMatchers("/api/auth/login").permitAll()
                            // 所有请求登录后才能访问
                            .anyRequest().authenticated()
                    )
                    .formLogin((form) -> form
                            // 自定义登录请求的提交地址
                            .loginProcessingUrl("/api/auth/login")
                            // 自定义成功和失败处理
                            .successHandler(this::onAuthenticationSuccess)
                            .failureHandler(this::onAuthenticationFailure)
                    )
                    .logout(logout -> logout
                            .logoutUrl("/api/auth/logout")
                            .logoutSuccessHandler(this::onAuthenticationSuccess)
                    )
                    .exceptionHandling(exception -> exception
                            .authenticationEntryPoint(this::onAuthenticationFailure)
                    )
                    // 记住我功能的设置
                    .rememberMe(remember -> remember
                            .rememberMeParameter("remember")
                            .tokenRepository(this.persistentTokenRepository())
                            .tokenValiditySeconds(3600 * 24 * 7)
                            .userDetailsService(accountService)
                    )
                    // 跨域设置
                    .cors(cors -> cors
                            .configurationSource(this.corsConfiguration())
                    )
                    // 暂时关闭csrf
                    .csrf(AbstractHttpConfigurer::disable);

        } catch (Exception e) {
            throw new RuntimeException("Security配置初始化失败", e);
        }
        return http.build();
    }

    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        response.setCharacterEncoding("UTF-8");
        String msg = "";
        if(request.getRequestURI().startsWith("/api/auth/login")) {
            msg = "登陆";
        } else if(request.getRequestURI().startsWith("/api/auth/logout")) {
            msg = "退出登录";
        }
        response.getWriter().write(JSONObject.toJSONString(RestBean.success(msg)));
    }

    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(JSONObject.toJSONString(RestBean.failure(401, exception.getMessage())));
    }

    private CorsConfigurationSource corsConfiguration() {
        CorsConfiguration cors = new CorsConfiguration();
        // 允许前端地址跨域请求
        cors.addAllowedOrigin(frontendUrl);
        // 允许所有请求头
        cors.addAllowedHeader("*");
        // 允许所有HTTP方法: GET POST PUT DELETE
        cors.addAllowedMethod("*");
        // 允许cookies(记住我功能需要)
        cors.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 将配置应用到所有路径
        source.registerCorsConfiguration("/**", cors);
        return source;
    }

    // 第一次运行时要设置setCreateTableOnStartup(true)
    @Bean
    public PersistentTokenRepository persistentTokenRepository() {
        JdbcTokenRepositoryImpl tokenRepository = new JdbcTokenRepositoryImpl();
        tokenRepository.setDataSource(dataSource);
        tokenRepository.setCreateTableOnStartup(false);
//        tokenRepository.setCreateTableOnStartup(true);
        return tokenRepository;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
