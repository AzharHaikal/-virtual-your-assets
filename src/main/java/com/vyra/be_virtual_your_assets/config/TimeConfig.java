package com.vyra.be_virtual_your_assets.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Time zone setup (see {@code TimeService}): one UTC clock, and every {@link LocalDateTime} in a JSON
 * response written as a UTC instant with a trailing {@code Z} so clients convert it to local time.
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public JsonMapperBuilderCustomizer utcLocalDateTimeSerializer() {
        return builder -> builder.addModule(
                new SimpleModule("vyra-utc-local-date-time")
                        .addSerializer(LocalDateTime.class, new UtcLocalDateTimeSerializer()));
    }

    /** {@code 2026-10-22T01:30:00Z}: the value is a UTC instant (the application runs in UTC). */
    static class UtcLocalDateTimeSerializer extends ValueSerializer<LocalDateTime> {
        @Override
        public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext context) {
            gen.writeString(value.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        }
    }
}
