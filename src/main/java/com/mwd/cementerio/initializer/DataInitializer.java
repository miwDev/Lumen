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

    // --- DATOS MOCK ---
    private final String[] NOMBRES = {"Antonio", "Manuel", "Jose", "Maria", "Carmen", "Ana", "Isabel", "Laura", "David", "Javier", "Francisco", "Lucia", "Marta", "Sofia", "Diego", "Pablo"};
    private final String[] APELLIDOS = {"Garcia", "Gonzalez", "Rodriguez", "Fernandez", "Lopez", "Martinez", "Sanchez", "Perez", "Gomez", "Martin", "Jimenez", "Ruiz", "Diaz", "Moreno"};

    // --- IMÁGENES ASSETS ---
    private final String[] IMG_AYTOS = {
            "assets/aytoProfiles/5f890fec-5dfe-4a9e-95ed-9f5306d976ee.png",
            "assets/aytoProfiles/7ee9f52c-7cbd-4ab3-b4b0-64651087b398.svg",
            "assets/aytoProfiles/df495560-cf3e-474a-8235-43fa73b54b82.svg"
    };

    private final String[] IMG_CEMENTERIOS = {
            "assets/cemeteries/3458be0e-e793-42ca-8e6c-4047378d922e.jpg",
            "assets/cemeteries/a59e5ebc-6a96-41b7-9f6b-6b3b2e5935ad.png",
            "assets/images/cemeteryLogin.jpg",
            "assets/images/placeholderCem.png"
    };

    private final String IMG_PARCELA = "assets/images/parcela.jpg";
    private final String IMG_DIFUNTO = "assets/images/deceased.png";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🟢 INICIANDO CARGA DE DATOS ---");

        // 1. CARGA GEOGRÁFICA
        cargarGeografia();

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

        // 4. GENERAR DATOS DE PRUEBA
        if (clienteRepository.count() == 0) {
            System.out.println("--- 🎲 Generando escenarios de prueba masivos... ---");

            // Generar 50 clientes
            List<Cliente> clientes = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                clientes.add(createClienteRandom(roleCliente, i));
            }
            System.out.println("--- 👥 50 Clientes creados ---");

            // Escenarios detallados (Teléfonos con 6)
            createEscenarioUbeda(roleAyto, clientes);
            createEscenarioSimple("Madrid", "Madrid", "Cementerio de la Almudena", 28L, roleAyto, clientes);
            createEscenarioSimple("Barcelona", "Barcelona", "Cementerio de Montjuïc", 8L, roleAyto, clientes);
            createEscenarioSimple("Sevilla", "Sevilla", "Cementerio de San Fernando", 41L, roleAyto, clientes);
            createEscenarioSimple("Valencia", "Valencia", "Cementerio General", 46L, roleAyto, clientes);
            createEscenarioSimple("Bilbao", "Vizcaya", "Cementerio de Derio", 48L, roleAyto, clientes);
            createEscenarioSimple("Zaragoza", "Zaragoza", "Cementerio de Torrero", 50L, roleAyto, clientes);
            createEscenarioSimple("Granada", "Granada", "Cementerio de San José", 18L, roleAyto, clientes);
            createEscenarioSimple("Málaga", "Málaga", "Parque Cementerio", 29L, roleAyto, clientes);
        }

        System.out.println("--- ✅ CARGA COMPLETA SIN ERRORES ---");
    }

    // ======================================================================================
    // LÓGICA DE CARGA
    // ======================================================================================

    private void cargarGeografia() throws Exception {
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

        if (localidadRepository.count() == 0) {
            try (InputStream is = getClass().getResourceAsStream("/data/localidades.json")) {
                if (is != null) {
                    System.out.println("--- ⏳ Cargando localidades...");
                    List<LocalidadJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<>() {
                    });
                    Map<Long, Provincia> mapaProvincias = provinciaRepository.findAll().stream()
                            .collect(Collectors.toMap(Provincia::getId, Function.identity()));

                    List<Localidad> localidadesBatch = new ArrayList<>();
                    for (LocalidadJsonDTO dto : dtos) {
                        try {
                            Long idProv = Long.parseLong(dto.getParentCode());
                            Provincia prov = mapaProvincias.get(idProv);
                            if (prov != null) {
                                localidadesBatch.add(Localidad.builder().nombre(dto.getLabel()).provincia(prov).build());
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    localidadRepository.saveAll(localidadesBatch);
                    System.out.println("--- 🏘️ Localidades cargadas: " + localidadesBatch.size());
                }
            }
        }
    }

    private void createEscenarioUbeda(Role roleAyto, List<Cliente> clientes) {
        if (userRepository.existsByEmail("admin@ubeda.com")) return;

        Localidad ubeda = buscarLocalidad("Úbeda", 23L);
        Ayuntamiento ayto = Ayuntamiento.builder()
                .email("admin@ubeda.com").password(passwordEncoder.encode("1234"))
                .role(roleAyto).nombre("Ayuntamiento de Úbeda")
                .telefono("653750000") // Teléfono móvil para pasar validación
                .direccion("Plaza Vázquez de Molina, 1")
                .localidad(ubeda)
                .foto(getRandomImage(IMG_AYTOS))
                .build();
        ayuntamientoRepository.save(ayto);

        Cementerio c1 = createCementerio(ayto, "Cementerio San Nicasio", "Ctra. Vilches S/N - Ubeda");

        // Zonas
        Zona z1 = createZona("Patio Cuarto", TipoZona.NICHOS, c1);
        generateGridParcelas(z1, 8, 5, 4, clientes, 0.8); // 80% ocupadas

        Zona z2 = createZona("San Miguel", TipoZona.TUMBAS, c1);
        generateGridParcelas(z2, 6, 4, 2, clientes, 0.6);

        Zona z3 = createZona("Cripta Antigua", TipoZona.CRIPTA, c1);
        generateGridParcelas(z3, 4, 2, 6, clientes, 0.4);

        Zona z4 = createZona("Jardín de los Olivos", TipoZona.TUMBAS, c1);
        generateGridParcelas(z4, 10, 10, 1, clientes, 0.2);
    }

    private void createEscenarioSimple(String ciudad, String provincia, String nombreCem, Long provId, Role roleAyto, List<Cliente> clientes) {
        String email = "admin@" + ciudad.toLowerCase().replace("ñ", "n").replace(" ", "").replace("ü", "u") + ".com";
        if (userRepository.existsByEmail(email)) return;

        Localidad loc = buscarLocalidad(ciudad, provId);

        Ayuntamiento ayto = Ayuntamiento.builder()
                .email(email).password(passwordEncoder.encode("1234"))
                .role(roleAyto).nombre("Ayuntamiento de " + ciudad)
                .telefono("600" + String.format("%02d", provId) + "0000") // Teléfono móvil para pasar validación
                .direccion("Plaza Mayor, 1 - " + ciudad)
                .localidad(loc)
                .foto(getRandomImage(IMG_AYTOS))
                .build();
        ayuntamientoRepository.save(ayto);

        Cementerio c = createCementerio(ayto, nombreCem, "Ubicación Principal - " + ciudad);

        Zona z = createZona("Zona Norte", TipoZona.NICHOS, c);
        generateGridParcelas(z, 10, 5, 3, clientes, 0.5);

        Zona z2 = createZona("Ampliación Sur", TipoZona.TUMBAS, c);
        generateGridParcelas(z2, 5, 5, 2, clientes, 0.3);
    }

    private void generateGridParcelas(Zona zona, int cols, int rows, int capacidad, List<Cliente> clientes, double ocupacion) {
        for (int x = 1; x <= cols; x++) {
            for (int y = 1; y <= rows; y++) {
                Parcela p = Parcela.builder()
                        .coordenadaX((double) x).coordenadaY((double) y)
                        .capacidad(capacidad)
                        .foto(IMG_PARCELA)
                        .zona(zona)
                        .build();

                p = parcelaRepository.save(p);

                if (random.nextDouble() < ocupacion) {
                    Cliente c = clientes.get(random.nextInt(clientes.size()));

                    boolean caducada = random.nextDouble() < 0.10;
                    int yearsAgo = caducada ? (50 + random.nextInt(20)) : random.nextInt(30);

                    Concesion con = createConcesion(c, LocalDate.now().minusYears(yearsAgo), 50);
                    p.setConcesion(con);
                    parcelaRepository.save(p);

                    // Generar difuntos
                    int numDifuntos = random.nextInt(capacidad + 1);
                    for (int d = 0; d < numDifuntos; d++) {
                        createDifuntoRandom(p);
                    }
                }
            }
        }
    }

    private Cliente createClienteRandom(Role role, int index) {
        String nombre = NOMBRES[random.nextInt(NOMBRES.length)];
        String apellido1 = APELLIDOS[random.nextInt(APELLIDOS.length)];
        String apellido2 = APELLIDOS[random.nextInt(APELLIDOS.length)];

        String dni = String.format("%08d", 10000000 + index) + "A";
        // Teléfono móvil (6XXXXXXXX)
        String telefono = "6" + String.format("%08d", random.nextInt(99999999));

        return clienteRepository.save(Cliente.builder()
                .email("cliente" + index + "@test.com")
                .password(passwordEncoder.encode("1234"))
                .role(role)
                .nombre(nombre)
                .apellidos(apellido1 + " " + apellido2)
                .dni(dni)
                .telefono(telefono)
                .build());
    }

    private void createDifuntoRandom(Parcela p) {
        String nombre = NOMBRES[random.nextInt(NOMBRES.length)];
        String apellido1 = APELLIDOS[random.nextInt(APELLIDOS.length)];
        String apellido2 = APELLIDOS[random.nextInt(APELLIDOS.length)];

        int currentYear = LocalDate.now().getYear();
        // Defunción entre 1990 y hoy
        int yearDef = 1990 + random.nextInt(currentYear - 1990);

        // --- CORRECCIÓN CLAVE: Asegurar que nacimiento >= 1900 ---
        // La edad máxima posible es: Año Defunción - 1900
        int maxAge = yearDef - 1900;
        // Limitamos la edad a un rango razonable (ej. 95) o el máximo permitido
        int edad = random.nextInt(Math.min(95, maxAge));

        int yearNac = yearDef - edad;

        difuntoRepository.save(Difunto.builder()
                .nombre(nombre)
                .apellidos(apellido1 + " " + apellido2)
                .nacimientoYear(yearNac)
                .defuncionYear(yearDef)
                .mensaje(random.nextBoolean() ? "Recuerdo de tus hijos" : "Siempre en nuestros corazones")
                .fechaEntierro(LocalDate.of(yearDef, 1 + random.nextInt(11), 1 + random.nextInt(27)))
                .foto(IMG_DIFUNTO)
                .parcela(p)
                .build());
    }

    private Cementerio createCementerio(Ayuntamiento ayto, String nombre, String dir) {
        String telefono = "6" + String.format("%08d", random.nextInt(99999999));

        return cementerioRepository.save(Cementerio.builder()
                .nombre(nombre)
                .telefono(telefono)
                .direccion(dir)
                .ayuntamiento(ayto)
                .mapaUrl(getRandomImage(IMG_CEMENTERIOS))
                .build());
    }

    private Zona createZona(String nombre, TipoZona tipo, Cementerio cem) {
        double precioBase = switch (tipo) {
            case NICHOS -> 800.0;
            case TUMBAS -> 2500.0;
            case CRIPTA -> 6000.0;
            default -> 1000.0;
        };

        return zonaRepository.save(Zona.builder()
                .nombre(nombre)
                .tipo(tipo)
                .cementerio(cem)
                .precioUnitario(precioBase + (random.nextDouble() * 500))
                .build());
    }

    private Concesion createConcesion(Cliente c, LocalDate fecha, int anos) {
        LocalDate caducidad = fecha.plusYears(anos);
        boolean vencido = LocalDate.now().isAfter(caducidad);

        return concesionRepository.save(Concesion.builder()
                .cliente(c)
                .fechaCompra(fecha)
                .fechaCaducidad(caducidad)
                .precio(new BigDecimal(1000 + random.nextInt(2000)))
                .vencido(vencido)
                .build());
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private Localidad buscarLocalidad(String nombre, Long provId) {
        List<Localidad> localidades = localidadRepository.findByNombreContainingIgnoreCase(nombre);
        return localidades.stream()
                .filter(l -> l.getProvincia().getId().equals(provId))
                .findFirst()
                .orElseGet(() -> {
                    Provincia p = provinciaRepository.findById(provId).orElseGet(() ->
                            provinciaRepository.save(Provincia.builder().id(provId).nombre("Provincia " + provId).build())
                    );
                    return localidadRepository.save(Localidad.builder().nombre(nombre).provincia(p).build());
                });
    }

    private String getRandomImage(String[] images) {
        return images[random.nextInt(images.length)];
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