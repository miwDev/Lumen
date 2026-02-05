package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.facturacion.FacturacionRequestDTO;
import com.mwd.cementerio.dto.facturacion.FacturacionResponseDTO;
import com.mwd.cementerio.entity.Facturacion;
import com.mwd.cementerio.service.FacturacionService;
import com.mwd.cementerio.service.impl.PdfService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
public class FacturacionController {

    private final FacturacionService facturacionService;
    private final PdfService pdfService;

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


    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id) {
        FacturacionResponseDTO facturaDTO = facturacionService.getById(id);

        Map<String, Object> datos = new HashMap<>();
        datos.put("factura", facturaDTO);

        try {
            ClassPathResource imgFile = new ClassPathResource("images/logo-lumen.svg");
            byte[] bytes = StreamUtils.copyToByteArray(imgFile.getInputStream());
            String base64 = Base64.getEncoder().encodeToString(bytes);
            datos.put("logoLumen", "data:image/svg+xml;base64," + base64);

        } catch (Exception e) {
            System.err.println("No se pudo cargar el logo: " + e.getMessage());
            datos.put("logoLumen", null);
        }

        byte[] pdfBytes = pdfService.generarPdf("factura", datos);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Factura_" + facturaDTO.getNumeroFactura() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}