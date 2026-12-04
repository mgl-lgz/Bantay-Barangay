package cachemebaby.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {
    @GetMapping(value = "/api/status", produces = "text/plain")
    public String status() {
        return "Bantay Barangay is running.";
    }
}
