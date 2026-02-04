package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/clientes", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ClientesController {

    private final ClienteService clienteService;

    @GetMapping("")
    public ResponseEntity<Page<ClienteResponseDTO>> findClientes(
            @RequestParam(required = false) String search,
            org.springframework.data.domain.Pageable pageable
    ) {
        Page<ClienteResponseDTO> clteResponse = clienteService.findPaginated(search, pageable);
        return ResponseEntity.ok(clteResponse);
    }

    @GetMapping("/all")
    public ResponseEntity<List<ClienteResponseDTO>> findAll() {
        List<ClienteResponseDTO> cltesResponse = clienteService.findAll();
        return ResponseEntity.ok(cltesResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.getById(id));
    }

    @GetMapping("/dni/{dni}")
    public ResponseEntity<ClienteResponseDTO> getByDni(@PathVariable String dni) {
        return ResponseEntity.ok(clienteService.getByDni(dni));
    }

    @GetMapping("/concesion/{id}")
    public ResponseEntity<ClienteResponseDTO> getByConcesion(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.getByConcesionId(id));
    }


    @GetMapping("/exists-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(clienteService.existsByEmail(email));
    }

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> register(@Valid @RequestBody ClienteRequestDTO dto) {
        ClienteResponseDTO created = clienteService.registerCliente(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ClienteRequestDTO dto) {
        return ResponseEntity.ok(clienteService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clienteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}