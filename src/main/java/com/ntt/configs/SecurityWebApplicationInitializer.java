package com.ntt.configs;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

/**
 * Đăng ký Spring Security filter chain cho Tomcat (bắt buộc khi không dùng Spring Boot).
 */
public class SecurityWebApplicationInitializer extends AbstractSecurityWebApplicationInitializer {}
