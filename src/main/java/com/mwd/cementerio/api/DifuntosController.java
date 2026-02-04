package com.mwd.cementerio.api;


import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoResponseDTO;
import com.mwd.cementerio.service.DifuntoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/difuntos",
        produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DifuntosController {

    private final DifuntoService difuntoService;

    @GetMapping("/{id}")
    public ResponseEntity<DifuntoResponseDTO> getById(@PathVariable Long id) {
        DifuntoResponseDTO difuntoResponseDTO = difuntoService.getById(id);
        return ResponseEntity.ok(difuntoResponseDTO);
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByNombre(@PathVariable String nombre) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.getByNombre(nombre);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @GetMapping("/nombre")
    public ResponseEntity<DifuntoResponseDTO> getByNombreCompleto(
            @RequestParam String nombre,
            @RequestParam String apellidos) {
        DifuntoResponseDTO difuntoResponseDTO = difuntoService.getByNombreCompleto(nombre, apellidos);
        return ResponseEntity.ok(difuntoResponseDTO);
    }

    @GetMapping("/nacimiento/{year}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByNacimiento(@PathVariable int year) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.findByNacimientoY(year);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @GetMapping("/defuncion/{year}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByDefuncion(@PathVariable int year) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.findByDefuncionY(year);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @GetMapping("/entierro/{fecha}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByEntierro(@PathVariable LocalDate fecha) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.findByFechaEntierro(fecha);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @GetMapping("/parcela/{id}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByParcelaId(@PathVariable Long id) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.findByParcelaId(id);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @GetMapping("/concesion/{id}")
    public ResponseEntity<List<DifuntoResponseDTO>> findByConcesionId(@PathVariable Long id) {
        List<DifuntoResponseDTO> difuntosResponseDTO = difuntoService.findByConcesionId(id);
        return ResponseEntity.ok(difuntosResponseDTO);
    }

    @PostMapping
    public ResponseEntity<DifuntoResponseDTO> create(@Valid @RequestBody DifuntoRequestDTO difuntoRequestDTO) {
        DifuntoResponseDTO difuntoCreated = difuntoService.create(difuntoRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(difuntoCreated.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(difuntoCreated);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DifuntoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody DifuntoRequestDTO difuntoRequestDTO) {
        DifuntoResponseDTO updateDifunto = difuntoService.update(id, difuntoRequestDTO);
        return ResponseEntity.ok(updateDifunto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        difuntoService.delete(id);
        return ResponseEntity.noContent().build();
    }


}
