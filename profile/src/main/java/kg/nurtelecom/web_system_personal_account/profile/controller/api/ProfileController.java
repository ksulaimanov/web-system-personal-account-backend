package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.DashboardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @GetMapping
    public ResponseEntity<?> getProfilePage() {
        return new ResponseEntity<>(HttpStatus.OK);
    }


    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
