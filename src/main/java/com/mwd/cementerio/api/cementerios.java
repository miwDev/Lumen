package com.mwd.cementerio.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cementerios")
public class cementerios {

    @GetMapping
    public String listar() {
        return "¡ENHORABUENA! Has accedido con tu Token";
    }
}