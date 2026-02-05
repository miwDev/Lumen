package com.mwd.cementerio.api;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.ConcesionRepository;
import com.mwd.cementerio.repository.FacturacionRepository;
import com.mwd.cementerio.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagosController {

    private final PagoRepository pagoRepo;
    private final ConcesionRepository concesionRepo;
    private final FacturacionRepository facturacionRepository;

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

            if (pago.getFactura() != null) {
                Facturacion f = pago.getFactura();
                f.setPagada(false);
                facturacionRepository.save(f);
            }
        }

        pagoRepo.save(pago);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{referencia}")
    public ResponseEntity<Map<String, Object>> getEstadoPago(@PathVariable String referencia) {
        return pagoRepo.findByReferencia(referencia)
                .map(pago -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("referencia", pago.getReferencia());
                    response.put("estado", pago.getEstado());
                    response.put("importe", pago.getImporte());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}