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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AyuntamientoRepository ayuntamientoRepository;
    private final ClienteRepository clienteRepository;
    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;
    private final CementerioRepository cementerioRepository;
    private final ZonaRepository zonaRepository;
    private final ParcelaRepository parcelaRepository;
    private final ConcesionRepository concesionRepository;
    private final DifuntoRepository difuntoRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🎓 INICIANDO CARGA MAESTRA DE DATOS (VERSION VITAMINADA) ---");

        // 1. CARGA DE GEOGRAFÍA (JSON)
        if (provinciaRepository.count() == 0) {
            System.out.println("--> Poblando Provincias...");
            try (InputStream is = getClass().getResourceAsStream("/data/provincias.json")) {
                List<ProvinciaJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<List<ProvinciaJsonDTO>>() {
                });
                for (ProvinciaJsonDTO dto : dtos) {
                    provinciaRepository.save(Provincia.builder().id(Long.parseLong(dto.getCode())).nombre(dto.getLabel()).build());
                }
            }
        }
        if (localidadRepository.count() == 0) {
            System.out.println("--> Poblando Localidades...");
            try (InputStream is = getClass().getResourceAsStream("/data/localidades.json")) {
                List<LocalidadJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<List<LocalidadJsonDTO>>() {
                });
                for (LocalidadJsonDTO dto : dtos) {
                    Long idProv = Long.parseLong(dto.getParentCode());
                    provinciaRepository.findById(idProv).ifPresent(prov -> {
                        localidadRepository.save(Localidad.builder().nombre(dto.getLabel()).provincia(prov).build());
                    });
                }
            }
        }

        // 2. ROLES
        createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 3. ECOSISTEMA DE ÚBEDA
        if (!userRepository.existsByEmail("admin@ubeda.com")) {
            Localidad ubeda = localidadRepository.findByNombre("Úbeda").stream()
                    .filter(l -> l.getProvincia().getId() == 23L).findFirst().orElseThrow();

            Ayuntamiento aytoUbeda = Ayuntamiento.builder()
                    .email("admin@ubeda.com").password(passwordEncoder.encode("1234"))
                    .role(roleAyto).nombre("Ayuntamiento de Úbeda").telefono("600111222")
                    .direccion("Plaza Vázquez de Molina, 1").localidad(ubeda).build();
            ayuntamientoRepository.save(aytoUbeda);

            Cementerio cemUbeda = Cementerio.builder()
                    .nombre("Cementerio San Nicasio").telefono("653750001")
                    .direccion("Carretera de Vilches, S/N").ayuntamiento(aytoUbeda)
                    .mapaUrl("assets/maps/san_nicasio_map.jpg").build();
            cementerioRepository.save(cemUbeda);

            Zona zonaNichos = createZona("Patio Cuarto", TipoZona.NICHOS, cemUbeda);
            Zona zonaTumbas = createZona("San Miguel", TipoZona.TUMBAS, cemUbeda);

            // 4. CLIENTES ADICIONALES
            Cliente cliente1 = createCliente("juan@test.com", "Juan", "García Pérez", "12345678Z", roleCliente);
            Cliente cliente2 = createCliente("maria@test.com", "Maria", "López Ruiz", "87654321X", roleCliente);

            // 5. CONCESIONES
            Concesion con1 = createConcesion(cliente1, LocalDate.now().minusYears(10), 50, "1200.00");
            Concesion con2 = createConcesion(cliente2, LocalDate.now().minusYears(49), 50, "800.00"); // A punto de caducar

            // 6. PARCELA FAMILIAR (Nicho ocupado por 2 personas)
            Parcela n1 = Parcela.builder().coordenadaX(1.0).coordenadaY(1.0).capacidad(4)
                    .foto("nicho_familiar.jpg").zona(zonaNichos).concesion(con1).build();
            parcelaRepository.save(n1);

            createDifunto(n1, "Antonio", "García Saura", 1920, 1995, "Padre ejemplar");
            createDifunto(n1, "Isabel", "Pérez Ramos", 1925, 2005, "Siempre en nuestro corazón");

            // 7. PARCELA INDIVIDUAL (Tumba)
            Parcela t1 = Parcela.builder().coordenadaX(50.0).coordenadaY(50.0).capacidad(2)
                    .foto("tumba_lopez.jpg").zona(zonaTumbas).concesion(con2).build();
            parcelaRepository.save(t1);

            createDifunto(t1, "Ricardo", "López Senior", 1940, 2021, "Descansa en paz");

            // 8. RELLENO DE PARCELAS LIBRES
            createParcelasLibres(zonaNichos, 10);
            createParcelasLibres(zonaTumbas, 5);

            System.out.println("--- ✅ BASE DE DATOS POBLADA CON ÉXITO ---");
        }
    }

    // --- MÉTODOS AUXILIARES PARA LIMPIAR EL CÓDIGO ---

    private Cliente createCliente(String email, String nombre, String apellidos, String dni, Role role) {
        return clienteRepository.save(Cliente.builder()
                .email(email).password(passwordEncoder.encode("1234"))
                .role(role).nombre(nombre).apellidos(apellidos)
                .dni(dni).telefono("600000000").build());
    }

    private Concesion createConcesion(Cliente c, LocalDate fecha, int años, String precio) {
        return concesionRepository.save(Concesion.builder()
                .cliente(c).fechaCompra(fecha).fechaCaducidad(fecha.plusYears(años))
                .precio(new BigDecimal(precio)).vencido(false).build());
    }

    private void createDifunto(Parcela p, String nom, String ape, int nac, int def, String msg) {
        difuntoRepository.save(Difunto.builder()
                .nombre(nom).apellidos(ape).nacimientoYear(nac).defuncionYear(def)
                .mensaje(msg).fechaEntierro(LocalDate.of(def, 1, 1).plusDays(2))
                .parcela(p).build());
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private Zona createZona(String nombre, TipoZona tipo, Cementerio cem) {
        return zonaRepository.save(Zona.builder().nombre(nombre).tipo(tipo).cementerio(cem).build());
    }

    private void createParcelasLibres(Zona zona, int cantidad) {
        for (int i = 1; i <= cantidad; i++) {
            parcelaRepository.save(Parcela.builder()
                    .coordenadaX((double) i * 5).coordenadaY((double) i * 2)
                    .capacidad(2).foto("libre.jpg").zona(zona).concesion(null).build());
        }
    }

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