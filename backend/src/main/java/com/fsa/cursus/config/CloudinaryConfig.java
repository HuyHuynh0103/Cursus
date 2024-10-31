package com.fsa.cursus.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;
@Configuration
public class CloudinaryConfig {
    @Value(value = "${cloudinary.cloud_name}") // @Value : Llấy thông tin từ tập tin .properties và gán vào biến
    private String cloudName;

    @Value(value = "${cloudinary.api_key}")
    private String apiKey;

    @Value(value = "${cloudinary.api_secret}")
    private String apiSecret;

    @Value(value = "${cloudinary.secure}")
    private String secure;

    @Bean
    public Cloudinary cloudinary() {
        Map config = new HashMap();
        config.put("cloud_name", cloudName);
        config.put("api_key", apiKey);
        config.put("api_secret", apiSecret);
        config.put("secure", secure);
        return new Cloudinary(config);
    }
}
