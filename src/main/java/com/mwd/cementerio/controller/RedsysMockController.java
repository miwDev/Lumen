package com.mwd.cementerio.controller;

import com.mwd.cementerio.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/mock-redsys")
@RequiredArgsConstructor
public class RedsysMockController {

    private final PagoService pagoService;

    @GetMapping("/pay")
    public String showPaymentPage(
            @RequestParam("orderId") String orderId,
            @RequestParam("urlOk") String urlOk,
            @RequestParam("urlKo") String urlKo,
            Model model) {

        model.addAttribute("orderId", orderId);
        model.addAttribute("urlOk", urlOk);
        model.addAttribute("urlKo", urlKo);
        return "redsys-mock";
    }

    @PostMapping("/submit")
    public String processPayment(
            @RequestParam("orderId") String orderId,
            @RequestParam("action") String action,
            @RequestParam("urlOk") String urlOk,
            @RequestParam("urlKo") String urlKo) {

        boolean exito = "OK".equalsIgnoreCase(action);

        try {
            pagoService.confirmarPago(orderId, exito);
        } catch (Exception e) {
            return "redirect:" + urlKo;
        }
        String targetUrl = exito ? urlOk : urlKo;

        String separator = targetUrl.contains("?") ? "&" : "?";
        return "redirect:" + targetUrl;
    }
}