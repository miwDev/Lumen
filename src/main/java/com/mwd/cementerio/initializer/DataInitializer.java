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
import java.time.LocalDateTime;
import java.util.*;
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
    private final PagoRepository pagoRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    private final Random random = new Random();

    // --- ARRAYS PARA GENERACIÓN ALEATORIA DE DATOS ---
    private final String[] NOMBRES = {"Juan", "María", "José", "Ana", "Pedro", "Lucía", "Carlos", "Elena", "Miguel", "Sofia", "David", "Laura"};
    private final String[] APELLIDOS = {"García", "López", "Martínez", "Sánchez", "Pérez", "Gómez", "Ruiz", "Hernández", "Díaz", "Moreno"};
    private final String[] CALLES = {"Calle Mayor", "Avda. España", "C/ Real", "Paseo de la Constitución", "C/ Ancha", "Avda. del Parque", "Plaza Nueva", "Travesía del Sol"};

    // --- IMÁGENES ASSETS REALES ---
    private final String[] IMGS_AYTO = {
            "assets/aytoProfiles/5f890fec-5dfe-4a9e-95ed-9f5306d976ee.png",
            "assets/aytoProfiles/7ee9f52c-7cbd-4ab3-b4b0-64651087b398.svg",
            "assets/aytoProfiles/df495560-cf3e-474a-8235-43fa73b54b82.svg"
    };

    private final String[] IMGS_CEM = {
            "assets/cemeteries/3458be0e-e793-42ca-8e6c-4047378d922e.jpg",
            "assets/cemeteries/a59e5ebc-6a96-41b7-9f6b-6b3b2e5935ad.png",
            "assets/images/placeholderCem.png",
            "assets/images/cemeteryLogin.jpg"
    };

    private final String[] IMGS_PARCELA = {
            "assets/images/parcela.jpg",
            "assets/images/tombstone.jpg"
    };

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🟢 INICIANDO CARGA DE DATOS (FIXED PHONES) ---");

        // 1. CARGA GEOGRÁFICA
        cargarGeografia();

        // 2. ROLES
        Role roleAdmin = createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 3. GENERACIÓN DE DATOS
        if (userRepository.count() < 5) {

            // ADMIN PRINCIPAL
            createUser("admin@admin.com", "admin", roleAdmin);

            // --- GENERAR AYUNTAMIENTOS ---
            Ayuntamiento ayto1 = createAyuntamientoRandom("Ayuntamiento de Úbeda", "Úbeda", 23L, roleAyto);
            Ayuntamiento ayto2 = createAyuntamientoRandom("Ayuntamiento de Sevilla", "Sevilla", 41L, roleAyto);
            Ayuntamiento ayto3 = createAyuntamientoRandom("Ayuntamiento de Baeza", "Baeza", 23L, roleAyto);

            // --- GENERAR CEMENTERIOS ---
            Cementerio cem1 = createCementerioRandom("Cementerio San Ginés", ayto1);
            Cementerio cem2 = createCementerioRandom("Cementerio San Fernando", ayto2);
            Cementerio cem3 = createCementerioRandom("Cementerio Municipal", ayto3);

            // --- GENERAR ZONAS Y PARCELAS ---
            Zona z1Nichos = createZona(cem1, "Patio Los Olivos", TipoZona.NICHOS, 1500.0);
            List<Parcela> p1Nichos = createGridParcelas(z1Nichos, 5, 2);

            Zona z1Tumbas = createZona(cem1, "San Miguel", TipoZona.TUMBAS, 3500.0);
            List<Parcela> p1Tumbas = createGridParcelas(z1Tumbas, 4, 2);

            Zona z1Cripta = createZona(cem1, "Cripta Noble", TipoZona.CRIPTA, 12000.0);
            List<Parcela> p1Criptas = createGridParcelas(z1Cripta, 2, 1);

            createGridParcelas(createZona(cem2, "Zona Sur", TipoZona.NICHOS, 1000.0), 4, 3);
            createGridParcelas(createZona(cem3, "Entrada Principal", TipoZona.TUMBAS, 2500.0), 3, 2);

            // --- GENERAR CLIENTES Y CASOS DE PAGO ---

            // CASO 1: Compra PAGADA
            Cliente cliente1 = createClienteRandom(roleCliente);
            List<Parcela> compraPagada = List.of(p1Nichos.get(0), p1Nichos.get(1));
            crearConcesion(cliente1, compraPagada, EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 50);

            // CASO 2: Compra PENDIENTE
            Cliente cliente2 = createClienteRandom(roleCliente);
            List<Parcela> compraPendiente = List.of(p1Tumbas.get(0));
            crearConcesion(cliente2, compraPendiente, EstadoConcesion.PENDIENTE_PAGO, PaymentStatus.PENDIENTE, 25);

            // CASO 3: Compra VENCIDA
            Cliente cliente3 = createClienteRandom(roleCliente);
            List<Parcela> compraVencida = List.of(p1Criptas.get(0));
            crearConcesionVencida(cliente3, compraVencida);

            // CASO 4: Cliente sin compras
            createClienteRandom(roleCliente);

            System.out.println("--- 🧪 Datos cargados correctamente con validaciones OK ---");
        } else {
            System.out.println("--- ⏩ Base de datos ya poblada ---");
        }
        System.out.println("--- ✅ INITIALIZER FINALIZADO ---");
    }

    // ======================================================================================
    // GENERADORES ALEATORIOS CORREGIDOS
    // ======================================================================================

    private String getRandomDni() {
        int num = random.nextInt(90000000) + 10000000;
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        return num + "" + letras.charAt(num % 23);
    }

    // CORRECCIÓN: Genera solo teléfonos móviles válidos (empiezan por 6 o 7)
    // para cumplir con la validación de Cliente: regexp = "^(\\+34|0034|34)?[67]\\d{8}$"
    private String getRandomMobilePhone() {
        int prefix = random.nextBoolean() ? 6 : 7;
        return prefix + String.format("%08d", random.nextInt(100000000));
    }

    // Para Ayuntamientos, si permiten fijos (empiezan por 8 o 9), usamos este otro
    private String getRandomLandlineOrMobile() {
        int[] prefixes = {6, 7, 8, 9};
        int prefix = prefixes[random.nextInt(prefixes.length)];
        return prefix + String.format("%08d", random.nextInt(100000000));
    }

    private String getRandomAddress() {
        String calle = CALLES[random.nextInt(CALLES.length)];
        return calle + ", " + (random.nextInt(100) + 1) + " - " + UUID.randomUUID().toString().substring(0, 4);
    }

    private String getRandomImage(String[] images) {
        return images[random.nextInt(images.length)];
    }

    // ======================================================================================
    // MÉTODOS DE CREACIÓN
    // ======================================================================================

    private void createUser(String email, String pass, Role role) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(User.builder().email(email).password(passwordEncoder.encode(pass)).role(role).build());
        }
    }

    private Cliente createClienteRandom(Role role) {
        String nombre = NOMBRES[random.nextInt(NOMBRES.length)];
        String apellido = APELLIDOS[random.nextInt(APELLIDOS.length)];
        String email = nombre.toLowerCase() + "." + apellido.toLowerCase() + System.nanoTime() + "@test.com";

        return clienteRepository.save(Cliente.builder()
                .email(email)
                .password(passwordEncoder.encode("1234"))
                .role(role)
                .nombre(nombre)
                .apellidos(apellido + " " + APELLIDOS[random.nextInt(APELLIDOS.length)])
                .dni(getRandomDni())
                .telefono(getRandomMobilePhone()) // <--- USAMOS EL GENERADOR DE MÓVILES
                .direccion(getRandomAddress())
                .build());
    }

    private Ayuntamiento createAyuntamientoRandom(String nombreBase, String localidadNombre, Long provId, Role role) {
        Localidad localidad = buscarLocalidad(localidadNombre, provId);
        String email = "ayto." + localidadNombre.toLowerCase().replace(" ", "") + random.nextInt(9999) + "@gob.es";

        // Asumiendo que Ayuntamiento permite fijos, usamos el generador mixto.
        // Si Ayuntamiento también requiere solo móviles, cambia a getRandomMobilePhone()
        return ayuntamientoRepository.save(Ayuntamiento.builder()
                .email(email)
                .password(passwordEncoder.encode("1234"))
                .role(role)
                .nombre(nombreBase)
                .telefono(getRandomMobilePhone()) // Por seguridad usamos móviles aquí también para evitar fallos si la entidad es estricta
                .direccion(getRandomAddress())
                .localidad(localidad)
                .foto(getRandomImage(IMGS_AYTO))
                .build());
    }

    private Cementerio createCementerioRandom(String nombreBase, Ayuntamiento ayto) {
        return cementerioRepository.save(Cementerio.builder()
                .nombre(nombreBase)
                .direccion(getRandomAddress())
                .telefono(getRandomMobilePhone()) // Usamos móvil válido por defecto
                .ayuntamiento(ayto)
                .mapaUrl(getRandomImage(IMGS_CEM))
                .build());
    }

    private Zona createZona(Cementerio cem, String nombre, TipoZona tipo, Double precio) {
        return zonaRepository.save(Zona.builder()
                .nombre(nombre)
                .tipo(tipo)
                .cementerio(cem)
                .precioUnitario(precio)
                .build());
    }

    private List<Parcela> createGridParcelas(Zona zona, int cols, int rows) {
        List<Parcela> parcelas = new ArrayList<>();
        for (int x = 1; x <= cols; x++) {
            for (int y = 1; y <= rows; y++) {
                parcelas.add(parcelaRepository.save(Parcela.builder()
                        .coordenadaX((double) x).coordenadaY((double) y)
                        .capacidad(zona.getTipo() == TipoZona.NICHOS ? 1 : 4)
                        .foto(getRandomImage(IMGS_PARCELA))
                        .zona(zona)
                        .build()));
            }
        }
        return parcelas;
    }

    // --- ESCENARIOS DE CONCESIÓN ---

    private void crearConcesion(Cliente cliente, List<Parcela> parcelas, EstadoConcesion estConcesion, PaymentStatus estPago, int anios) {
        BigDecimal total = BigDecimal.ZERO;
        for (Parcela p : parcelas) total = total.add(BigDecimal.valueOf(p.getZona().getPrecioUnitario()));

        if (anios > 0) {
            double multiplicador = 1 + (anios * 0.05);
            total = total.multiply(BigDecimal.valueOf(multiplicador));
        }

        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now())
                .fechaCaducidad(LocalDate.now().plusYears(anios))
                .precio(total)
                .vencido(false)
                .estado(estConcesion)
                .build();
        concesion = concesionRepository.save(concesion);

        for (Parcela p : parcelas) {
            p.setConcesion(concesion);
            parcelaRepository.save(p);
        }

        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(estPago)
                .concesion(concesion)
                .build());
    }

    private void crearConcesionVencida(Cliente cliente, List<Parcela> parcelas) {
        BigDecimal total = BigDecimal.valueOf(1200.00);
        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now().minusYears(51))
                .fechaCaducidad(LocalDate.now().minusYears(1))
                .precio(total)
                .vencido(true)
                .estado(EstadoConcesion.VENCIDA)
                .build();
        concesion = concesionRepository.save(concesion);

        for (Parcela p : parcelas) {
            p.setConcesion(concesion);
            parcelaRepository.save(p);
        }

        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now().minusYears(51))
                .metodo(MetodoPago.TRANSFERENCIA)
                .estado(PaymentStatus.COMPLETADO)
                .concesion(concesion)
                .build());
    }

    // --- CARGA GEOGRÁFICA ---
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
                }
            }
        }
        if (localidadRepository.count() == 0) {
            try (InputStream is = getClass().getResourceAsStream("/data/localidades.json")) {
                if (is != null) {
                    List<LocalidadJsonDTO> dtos = objectMapper.readValue(is, new TypeReference<>() {
                    });
                    Map<Long, Provincia> mapaProvincias = provinciaRepository.findAll().stream()
                            .collect(Collectors.toMap(Provincia::getId, Function.identity()));
                    List<Localidad> batch = new ArrayList<>();
                    for (LocalidadJsonDTO dto : dtos) {
                        try {
                            Long idProv = Long.parseLong(dto.getParentCode());
                            if (mapaProvincias.containsKey(idProv)) {
                                batch.add(Localidad.builder().nombre(dto.getLabel()).provincia(mapaProvincias.get(idProv)).build());
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    localidadRepository.saveAll(batch);
                }
            }
        }
    }

    private Localidad buscarLocalidad(String nombre, Long provId) {
        List<Localidad> localidades = localidadRepository.findByNombreContainingIgnoreCase(nombre);
        return localidades.stream()
                .filter(l -> l.getProvincia().getId().equals(provId))
                .findFirst()
                .orElseGet(() -> {
                    Provincia p = provinciaRepository.findById(provId).orElse(null);
                    return localidadRepository.save(Localidad.builder().nombre(nombre).provincia(p).build());
                });
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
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