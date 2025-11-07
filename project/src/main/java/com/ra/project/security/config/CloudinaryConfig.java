package com.ra.project.security.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dcmtkk2mw",
                "api_key", "663139661167425",
                "api_secret", "zx0Q2GMceFfdaqNkjgllJdqtTC8",
                "secure", true
        ));
    }
}
