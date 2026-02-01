package com.mwd.cementerio.api;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.ConcesionRepository;
import com.mwd.cementerio.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagosController {

    private final PagoRepository pagoRepo;
    private final ConcesionRepository concesionRepo;

    @PostMapping("/callback")
    public ResponseEntity<Void> callback(@RequestBody Map<String, String> body) {
        String referencia = body.get("orderId");
        String responseCode = body.get("responseCode");

        Pago pago = pagoRepo.findByReferencia(referencia)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        if (pago.getEstado() != PaymentStatus.PENDIENTE) {
            return ResponseEntity.ok().build();
        }

        if ("0000".equals(responseCode)) {
            pago.setEstado(PaymentStatus.COMPLETADO);

            if (pago.getConcesion() != null) {
                Concesion c = pago.getConcesion();
                c.setEstado(EstadoConcesion.ACTIVA);
                concesionRepo.save(c);
            }
        } else {
            pago.setEstado(PaymentStatus.FALLIDO);
        }

        pagoRepo.save(pago);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{referencia}")
    public ResponseEntity<Pago> getEstadoPago(@PathVariable String referencia) {
        return pagoRepo.findByReferencia(referencia)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}