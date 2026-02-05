package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoResponseDTO;
import com.mwd.cementerio.service.DifuntoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/difuntos", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DifuntosController {

    private final DifuntoService difuntoService;

    @GetMapping("/{id}")
    public ResponseEntity<DifuntoResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(difuntoService.getById(id));
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByNombre(@PathVariable String nombre) {
        return ResponseEntity.ok(difuntoService.getByNombre(nombre));
    }

    @GetMapping("/nombre")
    public ResponseEntity<DifuntoResponseDTO> getByNombreCompleto(
            @RequestParam String nombre,
            @RequestParam String apellidos) {
        return ResponseEntity.ok(difuntoService.getByNombreCompleto(nombre, apellidos));
    }

    @GetMapping("/nacimiento/{year}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByNacimiento(@PathVariable("year") int year) {
        return ResponseEntity.ok(difuntoService.findByNacimientoY(year));
    }

    @GetMapping("/defuncion/{year}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByDefuncion(@PathVariable("year") int year) {
        return ResponseEntity.ok(difuntoService.findByDefuncionY(year));
    }

    @GetMapping("/entierro/{fecha}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByEntierro(@PathVariable LocalDate fecha) {
        return ResponseEntity.ok(difuntoService.findByFechaEntierro(fecha));
    }

    @GetMapping("/parcela/{id}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByParcelaId(@PathVariable Long id) {
        return ResponseEntity.ok(difuntoService.findByParcelaId(id));
    }

    @GetMapping("/concesion/{id}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByConcesionId(@PathVariable Long id) {
        return ResponseEntity.ok(difuntoService.findByConcesionId(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DifuntoResponseDTO> create(
            @Valid @ModelAttribute DifuntoRequestDTO difuntoRequestDTO,
            @RequestParam(value = "file", required = false) MultipartFile foto) {

        DifuntoResponseDTO difuntoCreated = difuntoService.create(difuntoRequestDTO, foto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(difuntoCreated.getId()).toUri();
        return ResponseEntity.created(location).body(difuntoCreated);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DifuntoResponseDTO> update(
            @PathVariable Long id,
            @Valid @ModelAttribute DifuntoRequestDTO difuntoRequestDTO,
            @RequestParam(value = "file", required = false) MultipartFile foto) {

        return ResponseEntity.ok(difuntoService.update(id, difuntoRequestDTO, foto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        difuntoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}