package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.admin.StatsResponseDTO;
import com.mwd.cementerio.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/admin")
    public ResponseEntity<StatsResponseDTO> getAdminStats() {
        return ResponseEntity.ok(statsService.getAdminStats());
    }
}