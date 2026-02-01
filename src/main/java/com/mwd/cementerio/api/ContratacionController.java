package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;
import com.mwd.cementerio.service.ContratacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/contratacion")
@RequiredArgsConstructor
@CrossOrigin
public class ContratacionController {

    private final ContratacionService contratacionService;

    @PostMapping("/iniciar")
    public ResponseEntity<Map<String, String>> iniciarContratacion(@RequestBody ContratacionRequestDTO request) {
        Map<String, String> response = contratacionService.procesarContratacion(request);

        return ResponseEntity.ok(response);
    }
}