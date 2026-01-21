package com.mwd.cementerio.api;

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
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ClienteService clienteService;
    private final AyuntamientoService ayuntamientoService;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        return ResponseEntity.ok(new TokenResponse(token));
    }

    @PostMapping("/register/ayuntamiento")
    public ResponseEntity<AyuntamientoResponseDTO> registerAyto(@RequestBody @Valid AyuntamientoRequestDTO aytoDTO) {
        AyuntamientoResponseDTO ayuntamientoResponse = ayuntamientoService.registerAyuntamiento(aytoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(ayuntamientoResponse);
    }

    @PostMapping("/register/cliente")
    public ResponseEntity<ClienteResponseDTO> registerClte(@RequestBody @Valid ClienteRequestDTO clteDTO) {
        ClienteResponseDTO clienteResponse = clienteService.registerCliente(clteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteResponse);
    }
}
