package com.mwd.cementerio.initializer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.*;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;

    // Jackson para procesar los JSON
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🌍 INICIANDO CARGA DE GEOGRAFÍA ---");

        // 1. CARGA DE PROVINCIAS
        // Usamos el 'code' del JSON como ID manual
        if (provinciaRepository.count() == 0) {
            System.out.println("--> Cargando Provincias...");
            try (InputStream is = getClass().getResourceAsStream("/data/provincias.json")) {
                List<ProvinciaJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<List<ProvinciaJsonDTO>>() {
                });
                for (ProvinciaJsonDTO dto : dtos) {
                    Long idProv = Long.parseLong(dto.getCode());
                    provinciaRepository.save(Provincia.builder()
                            .id(idProv)
                            .nombre(dto.getLabel())
                            .build());
                }
                System.out.println("--> Provincias guardadas correctamente.");
            }
        }

        // 2. CARGA DE LOCALIDADES
        // El ID es autoincremental, vinculamos por parent_code
        if (localidadRepository.count() == 0) {
            System.out.println("--> Cargando Localidades (este proceso puede tardar unos segundos)...");
            try (InputStream is = getClass().getResourceAsStream("/data/localidades.json")) {
                List<LocalidadJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<List<LocalidadJsonDTO>>() {
                });

                for (LocalidadJsonDTO dto : dtos) {
                    Long idProv = Long.parseLong(dto.getParentCode());

                    // Solo guardamos si la provincia existe en nuestra BD
                    provinciaRepository.findById(idProv).ifPresent(prov -> {
                        localidadRepository.save(Localidad.builder()
                                .nombre(dto.getLabel())
                                .provincia(prov)
                                .build());
                    });
                }
                System.out.println("--> Localidades guardadas correctamente.");
            }
        }

        System.out.println("--- ✅ GEOGRAFÍA COMPLETADA ---");

        // Dejamos el resto para después como has pedido.
    }

    // --- Clases DTO internas para mapear los JSON de recursos ---

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ProvinciaJsonDTO {
        @JsonProperty("code")
        private String code;
        @JsonProperty("label")
        private String label;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class LocalidadJsonDTO {
        @JsonProperty("parent_code")
        private String parentCode;
        @JsonProperty("label")
        private String label;
    }
}