package com.sportygroup.f1betting.config;

import com.sportygroup.f1betting.domain.SessionType;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, SessionType.class,
                source -> SessionType.valueOf(source.trim().toUpperCase(Locale.ROOT)));
    }
}
