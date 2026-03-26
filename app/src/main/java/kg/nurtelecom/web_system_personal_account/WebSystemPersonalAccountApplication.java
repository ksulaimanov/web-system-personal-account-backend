package kg.nurtelecom.web_system_personal_account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class WebSystemPersonalAccountApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebSystemPersonalAccountApplication.class, args);
    }

}