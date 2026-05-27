package com.ntt.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.client.RestTemplate;

@Configuration
@PropertySource("classpath:application.properties")
public class MomoConfigs {

    @Bean
    public RestTemplate momoRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    public MomoProperties momoProperties(
            @Value("${momo.partner-code}") String partnerCode,
            @Value("${momo.access-key}") String accessKey,
            @Value("${momo.secret-key}") String secretKey,
            @Value("${momo.endpoint}") String endpoint,
            @Value("${momo.redirect-url}") String redirectUrl,
            @Value("${momo.ipn-url}") String ipnUrl) {
        return new MomoProperties(partnerCode, accessKey, secretKey, endpoint, redirectUrl, ipnUrl);
    }

    public record MomoProperties(
            String partnerCode,
            String accessKey,
            String secretKey,
            String endpoint,
            String redirectUrl,
            String ipnUrl) {}
}
