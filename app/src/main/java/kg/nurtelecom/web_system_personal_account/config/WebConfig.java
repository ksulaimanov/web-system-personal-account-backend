package kg.nurtelecom.web_system_personal_account.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", controllerType ->
                controllerType.getPackageName()
                        .equals("kg.nurtelecom.web_system_personal_account.controller.api"));
    }
}