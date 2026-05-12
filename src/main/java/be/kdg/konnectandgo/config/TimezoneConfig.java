package be.kdg.konnectandgo.config;

import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class TimezoneConfig {

    public TimezoneConfig() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Brussels"));
    }
}
