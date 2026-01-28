package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.authResponse.AuthResponse;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.entity.User;
import com.mwd.cementerio.security.LoginRequest;
import com.mwd.cementerio.security.jwt.JwtService;
import com.mwd.cementerio.security.jwt.TokenResponse;
import com.mwd.cementerio.service.AyuntamientoService;
import com.mwd.cementerio.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/auth")
public class AuthController {

    private final ClienteService clienteService;
    private final AyuntamientoService ayuntamientoService;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();
        String role = "ROLE_" + user.getRole().getName();
        String token = jwtService.generateToken(user);

        return ResponseEntity.ok(new AuthResponse(
                token,
                user.getUsername(),
                role,
                user.getId()
        ));
    }

    @PostMapping(value = "/register/ayuntamiento", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AyuntamientoResponseDTO> registerAyuntamiento(
            @Valid @RequestPart("ayuntamiento") AyuntamientoRequestDTO registerRequest,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {

        return ResponseEntity.ok(ayuntamientoService.registerAyuntamiento(registerRequest, foto));
    }

    @PostMapping("/register/cliente")
    public ResponseEntity<ClienteResponseDTO> registerClte(@RequestBody @Valid ClienteRequestDTO clteDTO) {
        ClienteResponseDTO clienteResponse = clienteService.registerCliente(clteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteResponse);
    }
}
