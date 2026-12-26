package com.koxy.peerlearning.config;

import com.koxy.peerlearning.api.generated.model.SortCriteria;
import com.koxy.peerlearning.api.generated.model.SortType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.OffsetDateTime;
import java.util.Optional;

@EnableJpaAuditing(dateTimeProviderRef = "auditingDateTimeProvider")
@Configuration
public class Config implements WebMvcConfigurer {

    @Bean
    public DateTimeProvider auditingDateTimeProvider() {
        return () -> Optional.of(OffsetDateTime.now());
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, SortCriteria.class, SortCriteria::fromValue);
        registry.addConverter(String.class, SortType.class, SortType::fromValue);
    }
}
