package kg.nurtelecom.web_system_personal_account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Главное приложение Web System Personal Account.
 *
 * Это единственный класс который содержит main метод.
 * Все остальные модули содержат только бизнес-логику.
 *
 * Spring Boot автоматически сканирует все пакеты в проекте,
 * поэтому все Spring Components и остальное из всех модулей
 * будут подняты и зарегистрированы в Spring Context
 */
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class WebSystemPersonalAccountApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebSystemPersonalAccountApplication.class, args);
    }

}