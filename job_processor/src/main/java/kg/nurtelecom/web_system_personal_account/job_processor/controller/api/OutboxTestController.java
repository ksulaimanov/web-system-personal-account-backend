package kg.nurtelecom.web_system_personal_account.job_processor.controller.api;

import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxProcessorService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class OutboxTestController {

    private final OutboxProcessorService service;

    public OutboxTestController(OutboxProcessorService service) {
        this.service = service;
    }

    @PostMapping("/run-outbox")
    public void run() {
        service.processBatch();
    }
}