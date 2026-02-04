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

    // --- REPOSITORIOS ---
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

    // Repositorios añadidos para lógica completa
    private final ServicioRepository servicioRepository;
    private final TarifaRepository tarifaRepository;
    private final DifuntoRepository difuntoRepository;
    private final FacturacionRepository facturacionRepository;
    private final ServicioRealizadoRepository servicioRealizadoRepository;

    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    private final Random random = new Random();

    // --- ARRAYS DATOS ALEATORIOS ---
    private final String[] NOMBRES = {"Juan", "María", "José", "Ana", "Pedro", "Lucía", "Carlos", "Elena", "Miguel", "Sofia", "David", "Laura"};
    private final String[] APELLIDOS = {"García", "López", "Martínez", "Sánchez", "Pérez", "Gómez", "Ruiz", "Hernández", "Díaz", "Moreno"};
    private final String[] CALLES = {"Calle Mayor", "Avda. España", "C/ Real", "Paseo de la Constitución", "C/ Ancha", "Avda. del Parque", "Plaza Nueva"};
    private final String[] MENSAJES_EPITAFIO = {"Siempre en nuestro recuerdo", "Descansa en paz", "Tu familia no te olvida", "Amado padre y esposo", "Recuerdo eterno"};

    // --- ASSETS ---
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

    private final String IMG_DIFUNTO = "assets/images/placeholderUser.png";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("--- 🟢 INICIANDO CARGA DE DATOS COMPLETA ---");

        // 1. CARGA GEOGRÁFICA
        cargarGeografia();

        // 2. ROLES
        Role roleAdmin = createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 3. GENERACIÓN DE DATOS BASE
        if (userRepository.count() < 5) {

            // ADMIN
            createUser("admin@admin.com", "admin", roleAdmin);

            // --- AYUNTAMIENTOS ---
            Ayuntamiento ayto1 = createAyuntamientoRandom("Ayuntamiento de Úbeda", "Úbeda", 23L, roleAyto);
            Ayuntamiento ayto2 = createAyuntamientoRandom("Ayuntamiento de Sevilla", "Sevilla", 41L, roleAyto);
            Ayuntamiento ayto3 = createAyuntamientoRandom("Ayuntamiento de Baeza", "Baeza", 23L, roleAyto);

            // --- CEMENTERIOS ---
            Cementerio cem1 = createCementerioRandom("Cementerio San Ginés", ayto1);
            Cementerio cem2 = createCementerioRandom("Cementerio San Fernando", ayto2);
            Cementerio cem3 = createCementerioRandom("Cementerio Municipal", ayto3);

            // --- ZONAS Y PARCELAS (Capturamos todas las listas para usarlas luego) ---

            // Cementerio 1 (Úbeda)
            Zona z1Nichos = createZona(cem1, "Patio Los Olivos", TipoZona.NICHOS, 1500.0);
            List<Parcela> p1Nichos = createGridParcelas(z1Nichos, 5, 2);

            Zona z1Tumbas = createZona(cem1, "San Miguel", TipoZona.TUMBAS, 3500.0);
            List<Parcela> p1Tumbas = createGridParcelas(z1Tumbas, 4, 2);

            Zona z1Cripta = createZona(cem1, "Cripta Noble", TipoZona.CRIPTA, 12000.0);
            List<Parcela> p1Criptas = createGridParcelas(z1Cripta, 2, 1);

            // Cementerio 2 (Sevilla)
            Zona z2Sur = createZona(cem2, "Zona Sur", TipoZona.NICHOS, 1000.0);
            List<Parcela> p2Nichos = createGridParcelas(z2Sur, 4, 3); // 12 parcelas

            // Cementerio 3 (Baeza)
            Zona z3Entrada = createZona(cem3, "Entrada Principal", TipoZona.TUMBAS, 2500.0);
            List<Parcela> p3Tumbas = createGridParcelas(z3Entrada, 3, 2); // 6 parcelas

            // --- SERVICIOS Y TARIFAS (Necesarios antes de facturar) ---
            Servicio servInhumar = createServicioIfNotFound(TipoServicio.INHUMAR);
            Servicio servExhumar = createServicioIfNotFound(TipoServicio.EXHUMAR);

            createTarifa(cem1, servInhumar, 350.00);
            createTarifa(cem1, servExhumar, 500.00);
            createTarifa(cem2, servInhumar, 600.00); // Sevilla más caro
            createTarifa(cem3, servInhumar, 300.00); // Baeza más barato

            // --- CLIENTES Y CONCESIONES (GENERANDO FACTURAS Y PAGOS) ---

            // Cliente 1 (Ayto 1 - Úbeda) - Compra y Paga
            Cliente cliente1 = createClienteRandom(roleCliente);
            List<Parcela> compra1 = List.of(p1Nichos.get(0), p1Nichos.get(1));
            crearConcesionConFactura(cliente1, compra1, EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 50);

            // Cliente 2 (Ayto 1 - Úbeda) - Pendiente
            Cliente cliente2 = createClienteRandom(roleCliente);
            List<Parcela> compra2 = List.of(p1Tumbas.get(0));
            crearConcesionConFactura(cliente2, compra2, EstadoConcesion.PENDIENTE_PAGO, PaymentStatus.PENDIENTE, 25);

            // Cliente 3 (Ayto 1 - Úbeda) - Vencida antigua
            Cliente cliente3 = createClienteRandom(roleCliente);
            List<Parcela> compra3 = List.of(p1Criptas.get(0));
            crearConcesionVencida(cliente3, compra3);

            // Cliente 4 (Ayto 2 - Sevilla) - Compra Nueva
            Cliente cliente4 = createClienteRandom(roleCliente);
            List<Parcela> compra4 = List.of(p2Nichos.get(0), p2Nichos.get(1), p2Nichos.get(2));
            crearConcesionConFactura(cliente4, compra4, EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 10);

            // Cliente 5 (Ayto 3 - Baeza) - Compra
            Cliente cliente5 = createClienteRandom(roleCliente);
            List<Parcela> compra5 = List.of(p3Tumbas.get(0));
            crearConcesionConFactura(cliente5, compra5, EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 75);

            // Cliente sin compras
            createClienteRandom(roleCliente);

            // --- DIFUNTOS Y SERVICIOS REALIZADOS ---

            // Difunto en Úbeda (Cliente 1)
            Parcela parcelaUbeda = p1Nichos.get(0);
            Difunto difunto1 = createDifuntoRandom(parcelaUbeda);
            // Genera factura de inhumación asociada a Úbeda
            createFacturacionYServicioRealizado(cliente1, parcelaUbeda, servInhumar, difunto1.getFechaEntierro());

            // Difunto en Sevilla (Cliente 4)
            Parcela parcelaSevilla = p2Nichos.get(0);
            Difunto difunto2 = createDifuntoRandom(parcelaSevilla);
            // Genera factura de inhumación asociada a Sevilla
            createFacturacionYServicioRealizado(cliente4, parcelaSevilla, servInhumar, difunto2.getFechaEntierro());

            System.out.println("--- 🧪 Datos cargados correctamente con FACTURAS para todos los ayuntamientos ---");
        } else {
            System.out.println("--- ⏩ Base de datos ya poblada ---");
        }
        System.out.println("--- ✅ INITIALIZER FINALIZADO ---");
    }

    // ======================================================================================
    // MÉTODOS DE CREACIÓN DE ENTIDADES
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
                .telefono(getRandomMobilePhone())
                .direccion(getRandomAddress())
                .build());
    }

    private Ayuntamiento createAyuntamientoRandom(String nombreBase, String localidadNombre, Long provId, Role role) {
        Localidad localidad = buscarLocalidad(localidadNombre, provId);
        String email = "ayto." + localidadNombre.toLowerCase().replace(" ", "") + random.nextInt(9999) + "@gob.es";

        return ayuntamientoRepository.save(Ayuntamiento.builder()
                .email(email)
                .password(passwordEncoder.encode("1234"))
                .role(role)
                .nombre(nombreBase)
                .telefono(getRandomMobilePhone())
                .direccion(getRandomAddress())
                .localidad(localidad)
                .foto(getRandomImage(IMGS_AYTO))
                .build());
    }

    private Cementerio createCementerioRandom(String nombreBase, Ayuntamiento ayto) {
        return cementerioRepository.save(Cementerio.builder()
                .nombre(nombreBase)
                .direccion(getRandomAddress())
                .telefono(getRandomMobilePhone())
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

    // ======================================================================================
    // LÓGICA DE NEGOCIO: CONCESIONES, PAGOS Y FACTURAS
    // ======================================================================================

    private void crearConcesionConFactura(Cliente cliente, List<Parcela> parcelas, EstadoConcesion estConcesion, PaymentStatus estPago, int anios) {
        // 1. Calcular Precio Total
        BigDecimal total = BigDecimal.ZERO;
        for (Parcela p : parcelas) total = total.add(BigDecimal.valueOf(p.getZona().getPrecioUnitario()));

        if (anios > 0) {
            double multiplicador = 1 + (anios * 0.05);
            total = total.multiply(BigDecimal.valueOf(multiplicador));
        }

        // 2. Crear Concesión
        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now())
                .fechaCaducidad(LocalDate.now().plusYears(anios))
                .precio(total)
                .vencido(false)
                .estado(estConcesion)
                .build();
        concesion = concesionRepository.save(concesion);

        // 3. Vincular parcelas
        for (Parcela p : parcelas) {
            p.setConcesion(concesion);
            parcelaRepository.save(p);
        }

        // 4. Crear FACTURA (Crucial para asociar al ayuntamiento vía Pago)
        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("CON-" + LocalDate.now().getYear() + "-" + random.nextInt(999999))
                .fechaEmision(LocalDateTime.now())
                .importe(total)
                .pagada(estPago == PaymentStatus.COMPLETADO)
                .cliente(cliente)
                .build();
        factura = facturacionRepository.save(factura);

        // 5. Crear PAGO vinculado a Concesión Y Factura
        // NOTA: Se asume que Pago tiene un campo 'factura'. Si tu entidad no lo tiene explícito
        // pero la relación es OneToOne, Hibernate lo maneja, pero lo ideal es setearlo.
        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(estPago)
                .concesion(concesion)
                .factura(factura) // <--- VINCULACIÓN CRÍTICA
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

        // Factura Antigua
        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("OLD-" + (LocalDate.now().getYear() - 51) + "-" + random.nextInt(9999))
                .fechaEmision(LocalDateTime.now().minusYears(51))
                .importe(total)
                .pagada(true)
                .cliente(cliente)
                .build();
        factura = facturacionRepository.save(factura);

        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now().minusYears(51))
                .metodo(MetodoPago.TRANSFERENCIA)
                .estado(PaymentStatus.COMPLETADO)
                .concesion(concesion)
                .factura(factura) // <--- VINCULACIÓN CRÍTICA
                .build());
    }

    // ======================================================================================
    // MÉTODOS HELPER (SERVICIOS, TARIFAS, DIFUNTOS)
    // ======================================================================================

    private Servicio createServicioIfNotFound(TipoServicio tipo) {
        return servicioRepository.findAll().stream()
                .filter(s -> s.getTipo() == tipo)
                .findFirst()
                .orElseGet(() -> servicioRepository.save(Servicio.builder().tipo(tipo).build()));
    }

    private void createTarifa(Cementerio cem, Servicio servicio, Double precio) {
        Integer anio = LocalDate.now().getYear();
        Optional<Tarifa> existente = tarifaRepository.findByServicio_IdAndCementerio_IdAndAnio(
                servicio.getId(), cem.getId(), anio);

        if (existente.isEmpty()) {
            tarifaRepository.save(Tarifa.builder()
                    .cementerio(cem)
                    .servicio(servicio)
                    .precio(BigDecimal.valueOf(precio))
                    .anio(anio)
                    .activo(true)
                    .build());
        }
    }

    private Difunto createDifuntoRandom(Parcela parcela) {
        int yearNacimiento = 1930 + random.nextInt(60);
        int yearDefuncion = yearNacimiento + random.nextInt(30) + 1;
        if (yearDefuncion > 2026) yearDefuncion = 2025;

        LocalDate fechaEntierro = LocalDate.of(yearDefuncion, 1, 1).plusDays(random.nextInt(360));

        return difuntoRepository.save(Difunto.builder()
                .nombre(NOMBRES[random.nextInt(NOMBRES.length)])
                .apellidos(APELLIDOS[random.nextInt(APELLIDOS.length)] + " " + APELLIDOS[random.nextInt(APELLIDOS.length)])
                .nacimientoYear(yearNacimiento)
                .defuncionYear(yearDefuncion)
                .fechaEntierro(fechaEntierro)
                .mensaje(MENSAJES_EPITAFIO[random.nextInt(MENSAJES_EPITAFIO.length)])
                .foto(IMG_DIFUNTO)
                .parcela(parcela)
                .build());
    }

    private void createFacturacionYServicioRealizado(Cliente cliente, Parcela parcela, Servicio servicio, LocalDate fecha) {
        Integer anio = LocalDate.now().getYear();

        Optional<Tarifa> tarifaOpt = tarifaRepository.findByServicio_IdAndCementerio_IdAndAnio(
                servicio.getId(), parcela.getZona().getCementerio().getId(), anio);

        BigDecimal precioServicio = tarifaOpt.map(Tarifa::getPrecio).orElse(BigDecimal.valueOf(100.0));

        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("SERV-" + anio + "-" + random.nextInt(999999))
                .fechaEmision(fecha.atStartOfDay())
                .importe(precioServicio)
                .pagada(true)
                .cliente(cliente)
                .build();

        factura = facturacionRepository.save(factura);

        // Servicio Realizado (esto asocia la factura indirectamente al cementerio por la parcela)
        ServicioRealizado sr = ServicioRealizado.builder()
                .precio(precioServicio)
                .fechaRealizacion(fecha)
                .servicio(servicio)
                .factura(factura)
                .parcela(parcela)
                .build();
        servicioRealizadoRepository.save(sr);
    }

    // ======================================================================================
    // GENERADORES Y CARGA GEOGRÁFICA
    // ======================================================================================

    private String getRandomDni() {
        int num = random.nextInt(90000000) + 10000000;
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        return num + "" + letras.charAt(num % 23);
    }

    private String getRandomMobilePhone() {
        int prefix = random.nextBoolean() ? 6 : 7;
        return prefix + String.format("%08d", random.nextInt(100000000));
    }

    private String getRandomAddress() {
        String calle = CALLES[random.nextInt(CALLES.length)];
        return calle + ", " + (random.nextInt(100) + 1);
    }

    private String getRandomImage(String[] images) {
        return images[random.nextInt(images.length)];
    }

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