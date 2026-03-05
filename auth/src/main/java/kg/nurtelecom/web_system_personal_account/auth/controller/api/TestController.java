package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/security")
    public Map<Integer, String> test() {
        Map<Integer, String> test = new HashMap<>();
        test.put(1, "Test");
        return test;

    }
}
