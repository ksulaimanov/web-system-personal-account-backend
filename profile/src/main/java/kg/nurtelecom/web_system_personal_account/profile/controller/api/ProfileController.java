package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/profile")
public class ProfileController {

    @GetMapping
    public ResponseEntity<?> getProfilePage() {
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
