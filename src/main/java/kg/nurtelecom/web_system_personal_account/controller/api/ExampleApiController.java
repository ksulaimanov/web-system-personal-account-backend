package kg.nurtelecom.web_system_personal_account.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ExampleApiController {

    @GetMapping("/example")
    public Map<String, String> example() {
        return Map.of("message", "API is working");
    }
}