package com.mwd.cementerio.controller;

import com.mwd.cementerio.entity.Pago;
import com.mwd.cementerio.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller; // Ojo: @Controller, no @RestController
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Controller
@RequestMapping("/mock-redsys")
@RequiredArgsConstructor
public class RedsysMockController {

    private final PagoRepository pagoRepo;

    @GetMapping("/pay")
    public String pay(@RequestParam String orderId, Model model) {
        Pago pago = pagoRepo.findByReferencia(orderId)
                .orElseThrow(() -> new RuntimeException("Orden de pago no encontrada: " + orderId));

        model.addAttribute("orderId", pago.getReferencia());
        model.addAttribute("amount", pago.getImporte());

        return "redsys-mock";
    }

    @PostMapping("/result")
    public String result(@RequestParam String orderId, @RequestParam String responseCode) {
        RestTemplate rest = new RestTemplate();
        try {
            rest.postForEntity(
                    "http://localhost:8080/api/pagos/callback", // URL interna
                    Map.of("orderId", orderId, "responseCode", responseCode),
                    Void.class
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:http://localhost:4200/concesion/resultado-pago?orderId=" + orderId;
    }
}