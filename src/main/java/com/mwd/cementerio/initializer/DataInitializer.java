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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    private final Random random = new Random();
    private final String[] NOMBRES = {"Antonio", "Manuel", "Jose", "Maria", "Carmen", "Ana", "Isabel", "Laura"};
    private final String[] APELLIDOS = {"Garcia", "Gonzalez", "Rodriguez", "Fernandez", "Lopez", "Martinez"};

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🟢 INICIANDO CARGA DE DATOS ---");

        // 1. CARGA GEOGRÁFICA (OPTIMIZADA)
        // Cargar Provincias
        if (provinciaRepository.count() == 0) {
            try (InputStream is = getClass().getResourceAsStream("/data/provincias.json")) {
                if (is != null) {
                    List<ProvinciaJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<>() {
                    });
                    List<Provincia> provincias = dtos.stream()
                            .map(dto -> Provincia.builder().id(Long.parseLong(dto.getCode())).nombre(dto.getLabel()).build())
                            .collect(Collectors.toList());
                    provinciaRepository.saveAll(provincias);
                    System.out.println("--- 🌍 Provincias cargadas: " + provincias.size());
                }
            }
        }

        // Cargar Localidades (Batch Insert para rendimiento)
        if (localidadRepository.count() == 0) {
            try (InputStream is = getClass().getResourceAsStream("/data/localidades.json")) {
                if (is != null) {
                    System.out.println("--- ⏳ Cargando localidades (esto puede tardar un poco)...");
                    List<LocalidadJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<>() {
                    });

                    // Recuperamos todas las provincias en un Mapa para no hacer queries por cada localidad
                    Map<Long, Provincia> mapaProvincias = provinciaRepository.findAll().stream()
                            .collect(Collectors.toMap(Provincia::getId, Function.identity()));

                    List<Localidad> localidadesBatch = new ArrayList<>();

                    for (LocalidadJsonDTO dto : dtos) {
                        try {
                            Long idProv = Long.parseLong(dto.getParentCode());
                            Provincia prov = mapaProvincias.get(idProv);
                            if (prov != null) {
                                localidadesBatch.add(Localidad.builder()
                                        .nombre(dto.getLabel())
                                        .provincia(prov)
                                        .build());
                            }
                        } catch (NumberFormatException e) {
                            // Ignorar códigos raros si los hay
                        }
                    }
                    // Guardado masivo (mucho más rápido que save() en bucle)
                    localidadRepository.saveAll(localidadesBatch);
                    System.out.println("--- 🏘️ Localidades cargadas: " + localidadesBatch.size());
                }
            }
        }

        // 2. ROLES
        Role roleAdmin = createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 3. USUARIO ADMINISTRADOR GLOBAL
        if (!userRepository.existsByEmail("admin@admin.com")) {
            userRepository.save(User.builder()
                    .email("admin@admin.com")
                    .password(passwordEncoder.encode("admin"))
                    .role(roleAdmin)
                    .build());
            System.out.println("--- 👤 USUARIO ADMIN CREADO ---");
        }

        // 4. GENERAR DATOS DE PRUEBA (SOLO SI NO HAY CLIENTES)
        if (clienteRepository.count() == 0) {
            System.out.println("--- 🎲 Generando escenarios de prueba... ---");
            List<Cliente> clientes = new ArrayList<>();
            for (int i = 0; i < 15; i++) {
                clientes.add(createClienteRandom(roleCliente, i));
            }

            createEscenarioUbeda(roleAyto, clientes);
            createEscenarioSimple("Madrid", "Madrid", "Cementerio de la Almudena", 28L, roleAyto, clientes);
            createEscenarioSimple("Barcelona", "Barcelona", "Cementerio de Montjuïc", 8L, roleAyto, clientes);
            createEscenarioSimple("Sevilla", "Sevilla", "Cementerio de San Fernando", 41L, roleAyto, clientes);
            createEscenarioSimple("Valencia", "Valencia", "Cementerio General de Valencia", 46L, roleAyto, clientes);
            createEscenarioSimple("Bilbao", "Vizcaya", "Cementerio de Derio", 48L, roleAyto, clientes);
            createEscenarioSimple("Zaragoza", "Zaragoza", "Cementerio de Torrero", 50L, roleAyto, clientes);
        }

        System.out.println("--- ✅ CARGA COMPLETA SIN ERRORES ---");
    }

    // ======================================================================================
    // MÉTODOS AUXILIARES
    // ======================================================================================

    private void createEscenarioUbeda(Role roleAyto, List<Cliente> clientes) {
        if (userRepository.existsByEmail("admin@ubeda.com")) return;

        Localidad ubeda = buscarLocalidad("Úbeda", 23L);
        Ayuntamiento ayto = Ayuntamiento.builder()
                .email("admin@ubeda.com").password(passwordEncoder.encode("1234"))
                .role(roleAyto).nombre("Ayuntamiento de Úbeda")
                .telefono("653750000")
                .direccion("Plaza Vázquez de Molina, 1").localidad(ubeda).build();
        ayuntamientoRepository.save(ayto);

        Cementerio c1 = createCementerio(ayto, "Cementerio San Nicasio", "Ctra. Vilches S/N - Ubeda", "assets/maps/san_nicasio_map.jpg");

        Zona z1 = createZona("Patio Cuarto", TipoZona.NICHOS, c1);
        generateGridParcelas(z1, 6, 3, 4, clientes, 0.7);

        Zona z2 = createZona("San Miguel", TipoZona.TUMBAS, c1);
        generateGridParcelas(z2, 4, 2, 2, clientes, 0.5);

        Zona z3 = createZona("Cripta Antigua", TipoZona.CRIPTA, c1);
        generateGridParcelas(z3, 3, 1, 6, clientes, 0.3);
    }

    private void createEscenarioSimple(String ciudad, String provincia, String nombreCem, Long provId, Role roleAyto, List<Cliente> clientes) {
        String email = "admin@" + ciudad.toLowerCase().replace("ñ", "n").replace(" ", "") + ".com";
        if (userRepository.existsByEmail(email)) return;

        Localidad loc = buscarLocalidad(ciudad, provId);

        Ayuntamiento ayto = Ayuntamiento.builder()
                .email(email).password(passwordEncoder.encode("1234"))
                .role(roleAyto).nombre("Ayuntamiento de " + ciudad)
                .telefono("600" + String.format("%02d", provId) + "0000")
                .direccion("Plaza Mayor, 1 - " + ciudad)
                .localidad(loc).build();
        ayuntamientoRepository.save(ayto);

        Cementerio c = createCementerio(ayto, nombreCem, "Calle del Silencio, S/N - " + ciudad, null);

        Zona z = createZona("Zona Principal", TipoZona.NICHOS, c);
        generateGridParcelas(z, 5, 2, 3, clientes, 0.4);
    }

    private void generateGridParcelas(Zona zona, int cols, int rows, int capacidad, List<Cliente> clientes, double ocupacion) {
        for (int x = 1; x <= cols; x++) {
            for (int y = 1; y <= rows; y++) {
                Parcela p = Parcela.builder()
                        .coordenadaX((double) x).coordenadaY((double) y)
                        .capacidad(capacidad)
                        .foto("assets/parcelas/p_default.jpg")
                        .zona(zona)
                        .build();

                // Guardamos primero la parcela vacía para tener ID si es necesario
                p = parcelaRepository.save(p);

                if (random.nextDouble() < ocupacion) {
                    Cliente c = clientes.get(random.nextInt(clientes.size()));
                    boolean caducada = random.nextDouble() < 0.15;
                    int yearsAgo = caducada ? 55 : random.nextInt(30);

                    Concesion con = createConcesion(c, LocalDate.now().minusYears(yearsAgo), 50);
                    p.setConcesion(con);
                    // Actualizamos la parcela con la concesión
                    parcelaRepository.save(p);

                    int numDifuntos = random.nextInt(Math.min(2, capacidad)) + 1;
                    for (int d = 0; d < numDifuntos; d++) {
                        createDifuntoRandom(p);
                    }
                }
            }
        }
    }

    private Cliente createClienteRandom(Role role, int index) {
        String nombre = NOMBRES[random.nextInt(NOMBRES.length)];
        String apellido = APELLIDOS[random.nextInt(APELLIDOS.length)];
        String telefono = "6" + String.format("%08d", 10000000 + index);
        String dni = String.format("%08d", 10000000 + index) + "A";

        return clienteRepository.save(Cliente.builder()
                .email("cliente" + index + "@test.com").password(passwordEncoder.encode("1234"))
                .role(role).nombre(nombre).apellidos(apellido + " " + APELLIDOS[random.nextInt(APELLIDOS.length)])
                .dni(dni).telefono(telefono).build());
    }

    private void createDifuntoRandom(Parcela p) {
        String nombre = NOMBRES[random.nextInt(NOMBRES.length)];
        String apellido = APELLIDOS[random.nextInt(APELLIDOS.length)];
        int yearDef = 1990 + random.nextInt(34);

        difuntoRepository.save(Difunto.builder()
                .nombre(nombre)
                .apellidos(apellido + " " + APELLIDOS[random.nextInt(APELLIDOS.length)])
                .nacimientoYear(yearDef - random.nextInt(80))
                .defuncionYear(yearDef)
                .mensaje(random.nextBoolean() ? "D.E.P" : "Recuerdo familiar")
                .fechaEntierro(LocalDate.of(yearDef, 2, 1))
                .foto("assets/difuntos/default.jpg") // <--- ESTO FALTABA y causaba el error
                .parcela(p)
                .build());
    }

    private Cementerio createCementerio(Ayuntamiento ayto, String nombre, String dir, String mapUrl) {
        String telefono = "6" + String.format("%08d", random.nextInt(99999999));
        return cementerioRepository.save(Cementerio.builder()
                .nombre(nombre).telefono(telefono).direccion(dir)
                .ayuntamiento(ayto).mapaUrl(mapUrl).build());
    }

    private Zona createZona(String nombre, TipoZona tipo, Cementerio cem) {
        return zonaRepository.save(Zona.builder().nombre(nombre).tipo(tipo).cementerio(cem).build());
    }

    private Concesion createConcesion(Cliente c, LocalDate fecha, int años) {
        LocalDate caducidad = fecha.plusYears(años);
        return concesionRepository.save(Concesion.builder()
                .cliente(c).fechaCompra(fecha).fechaCaducidad(caducidad)
                .precio(new BigDecimal(1000)).vencido(LocalDate.now().isAfter(caducidad)).build());
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private Localidad buscarLocalidad(String nombre, Long provId) {
        // Buscamos primero en BD
        List<Localidad> localidades = localidadRepository.findByNombreContainingIgnoreCase(nombre);
        return localidades.stream()
                .filter(l -> l.getProvincia().getId().equals(provId))
                .findFirst()
                .orElseGet(() -> {
                    // Si no existe (caso raro si cargamos todo el JSON), la creamos al vuelo
                    Provincia p = provinciaRepository.findById(provId).orElseGet(() ->
                            provinciaRepository.save(Provincia.builder().id(provId).nombre("Provincia " + provId).build())
                    );
                    return localidadRepository.save(Localidad.builder().nombre(nombre).provincia(p).build());
                });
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