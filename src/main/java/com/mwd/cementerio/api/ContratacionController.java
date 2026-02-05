package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.ExhumacionRequestDTO;
import com.mwd.cementerio.entity.User;
import com.mwd.cementerio.service.ContratacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping(value = "/inhumacion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> solicitarInhumacion(
            @RequestPart("datos") @Valid DifuntoRequestDTO datos,
            @RequestPart(value = "foto", required = false) MultipartFile foto,
            @RequestParam("tarifaId") Long tarifaId,
            @AuthenticationPrincipal User user) {

        Map<String, String> response = contratacionService.procesarInhumacion(datos, foto, tarifaId, user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/exhumacion")
    public ResponseEntity<Map<String, String>> solicitarExhumacion(
            @RequestBody @Valid ExhumacionRequestDTO request,
            @RequestParam("tarifaId") Long tarifaId,
            @AuthenticationPrincipal User user) {

        Map<String, String> response = contratacionService.procesarExhumacion(request, tarifaId, user.getId());
        return ResponseEntity.ok(response);
    }
}