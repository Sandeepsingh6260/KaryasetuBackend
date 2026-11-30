package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success("UP", Map.of(
            "status", "UP",
            "service", "KaryasetuBackend",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
