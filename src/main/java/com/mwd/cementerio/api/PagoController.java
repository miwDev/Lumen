package com.mwd.cementerio.api;

import com.mwd.cementerio.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@CrossOrigin
public class PagoController {

    private final PagoService pagoService;

    @GetMapping("/callback")
    public ResponseEntity<String> procesarCallbackPago(
            @RequestParam("orderId") String referencia,
            @RequestParam("status") String status) {

        boolean exito = "OK".equalsIgnoreCase(status);

        try {
            pagoService.confirmarPago(referencia, exito);
            return ResponseEntity.ok("Pago procesado correctamente.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error procesando pago.");
        }
    }
}