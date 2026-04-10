package kz.sdu.cityhealth.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CityHealthApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CityHealthApiApplication.class, args);
    }

}
