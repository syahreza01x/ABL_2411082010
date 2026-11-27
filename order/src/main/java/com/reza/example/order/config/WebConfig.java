package com.reza.example.order.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // HANYA /api/order/secure yang diproteksi token JWT
        // Endpoint /api/order/** (publik) tetap bebas token agar pengujian email dan CQRS lancar
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/order/secure");
    }
}
