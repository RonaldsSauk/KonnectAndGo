package be.kdg.konnectandgo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KonnectAndGoApplication {

    public static void main(String[] args) {
        SpringApplication.run(KonnectAndGoApplication.class, args);
    }

}
