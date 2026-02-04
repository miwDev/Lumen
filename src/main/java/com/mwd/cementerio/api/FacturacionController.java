package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.facturacion.FacturacionRequestDTO;
import com.mwd.cementerio.dto.facturacion.FacturacionResponseDTO;
import com.mwd.cementerio.service.FacturacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
public class FacturacionController {

    private final FacturacionService facturacionService;

    @GetMapping("/ayuntamiento/{aytoId}")
    public ResponseEntity<Page<FacturacionResponseDTO>> getByAyuntamiento(
            @PathVariable Long aytoId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(facturacionService.findByAyuntamiento(aytoId, search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacturacionResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.getById(id));
    }

    @PostMapping
    public ResponseEntity<FacturacionResponseDTO> create(@Valid @RequestBody FacturacionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facturacionService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacturacionResponseDTO> update(@PathVariable Long id, @Valid @RequestBody FacturacionRequestDTO dto) {
        return ResponseEntity.ok(facturacionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        facturacionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<FacturacionResponseDTO>> getByCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(facturacionService.getByClienteId(clienteId));
    }

    @GetMapping("/buscar/numero")
    public ResponseEntity<FacturacionResponseDTO> getByNumeroFactura(@RequestParam String numero) {
        return ResponseEntity.ok(facturacionService.getByNumeroFactura(numero));
    }

    @GetMapping("/buscar/dni")
    public ResponseEntity<List<FacturacionResponseDTO>> searchByDni(@RequestParam String dni) {
        return ResponseEntity.ok(facturacionService.searchByDni(dni));
    }

    @GetMapping("/impagadas")
    public ResponseEntity<List<FacturacionResponseDTO>> getImpagadas() {
        return ResponseEntity.ok(facturacionService.getImpagadas());
    }

    @GetMapping("/buscar/fecha")
    public ResponseEntity<List<FacturacionResponseDTO>> getByFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(facturacionService.getByFechaEmision(fecha));
    }
}