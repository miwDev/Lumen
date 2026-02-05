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
    private final ServicioRepository servicioRepository;
    private final TarifaRepository tarifaRepository;
    private final DifuntoRepository difuntoRepository;
    private final FacturacionRepository facturacionRepository;
    private final ServicioRealizadoRepository servicioRealizadoRepository;

    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    private final Random random = new Random();

    // Aseguramos que los arrays base estén perfectamente capitalizados
    private final String[] NOMBRES = {"Juan", "Maria", "Jose", "Ana", "Pedro", "Lucia", "Carlos", "Elena", "Miguel", "Sofia", "David", "Laura", "Antonio", "Carmen", "Francisco", "Isabel"};
    private final String[] APELLIDOS = {"Garcia", "Lopez", "Martinez", "Sanchez", "Perez", "Gomez", "Ruiz", "Hernandez", "Diaz", "Moreno", "Muñoz", "Alvarez", "Romero", "Alonso"};
    private final String[] CALLES = {"Calle Mayor", "Avenida Espana", "Calle Real", "Paseo Constitucion", "Calle Ancha", "Avenida Parque", "Plaza Nueva"};
    private final String[] MENSAJES_EPITAFIO = {"Siempre en nuestro recuerdo", "Descansa en paz", "Tu familia no te olvida", "Amado padre y esposo", "Recuerdo eterno", "En el cielo nos encontraremos"};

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
        cargarGeografia();

        Role roleAdmin = createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        if (userRepository.count() < 5) {
            createUser("admin@admin.com", "admin", roleAdmin);

            Ayuntamiento ayto1 = createAyuntamientoRandom("Ayuntamiento de Ubeda", "Ubeda", 23L, roleAyto);
            Ayuntamiento ayto2 = createAyuntamientoRandom("Ayuntamiento de Sevilla", "Sevilla", 41L, roleAyto);
            Ayuntamiento ayto3 = createAyuntamientoRandom("Ayuntamiento de Baeza", "Baeza", 23L, roleAyto);

            Cementerio cem1 = createCementerioRandom("Cementerio San Gines", ayto1);
            Cementerio cem2 = createCementerioRandom("Cementerio San Fernando", ayto2);
            Cementerio cem3 = createCementerioRandom("Cementerio Municipal", ayto3);

            Zona z1Nichos = createZona(cem1, "Patio Los Olivos", TipoZona.NICHOS, 1500.0);
            List<Parcela> p1Nichos = createGridParcelas(z1Nichos, 10, 2);

            Zona z1Tumbas = createZona(cem1, "San Miguel", TipoZona.TUMBAS, 3500.0);
            List<Parcela> p1Tumbas = createGridParcelas(z1Tumbas, 4, 2);

            Zona z1Cripta = createZona(cem1, "Cripta Noble", TipoZona.CRIPTA, 12000.0);
            List<Parcela> p1Criptas = createGridParcelas(z1Cripta, 2, 1);

            Zona z2Sur = createZona(cem2, "Zona Sur", TipoZona.NICHOS, 1000.0);
            List<Parcela> p2Nichos = createGridParcelas(z2Sur, 8, 3);

            Zona z3Entrada = createZona(cem3, "Entrada Principal", TipoZona.TUMBAS, 2500.0);
            List<Parcela> p3Tumbas = createGridParcelas(z3Entrada, 3, 2);

            Servicio servInhumar = createServicioIfNotFound(TipoServicio.INHUMAR);
            Servicio servExhumar = createServicioIfNotFound(TipoServicio.EXHUMAR);

            createTarifa(cem1, servInhumar, 350.00);
            createTarifa(cem1, servExhumar, 500.00);
            createTarifa(cem2, servInhumar, 600.00);
            createTarifa(cem3, servInhumar, 300.00);

            Cliente cliente1 = createClienteRandom(roleCliente);
            crearConcesionConFactura(cliente1, List.of(p1Nichos.get(0), p1Nichos.get(1)), EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 50);

            Cliente cliente2 = createClienteRandom(roleCliente);
            crearConcesionConFactura(cliente2, List.of(p1Tumbas.get(0)), EstadoConcesion.PENDIENTE_PAGO, PaymentStatus.PENDIENTE, 25);

            Cliente cliente3 = createClienteRandom(roleCliente);
            crearConcesionVencida(cliente3, List.of(p1Criptas.get(0)));

            Cliente cliente4 = createClienteRandom(roleCliente);
            crearConcesionConFactura(cliente4, List.of(p2Nichos.get(0), p2Nichos.get(1), p2Nichos.get(2)), EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 10);

            Cliente cliente5 = createClienteRandom(roleCliente);
            crearConcesionConFactura(cliente5, List.of(p3Tumbas.get(0)), EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 75);

            // Difuntos Recientes
            Parcela parcelaUbeda = p1Nichos.get(0);
            Difunto difunto1 = createDifuntoRandom(parcelaUbeda, false);
            createFacturacionYServicioRealizado(cliente1, parcelaUbeda, servInhumar, difunto1.getFechaEntierro());

            // Difuntos Antiguos (>10 años)
            for (int i = 2; i < 7; i++) {
                Parcela p = p1Nichos.get(i);
                p.setConcesion(concesionRepository.findAll().get(0));
                parcelaRepository.save(p);
                Difunto d = createDifuntoRandom(p, true);
                createFacturacionYServicioRealizado(cliente1, p, servInhumar, d.getFechaEntierro());
            }

            for (int i = 3; i < 6; i++) {
                Parcela p = p2Nichos.get(i);
                p.setConcesion(concesionRepository.findAll().get(3));
                parcelaRepository.save(p);
                Difunto d = createDifuntoRandom(p, true);
                createFacturacionYServicioRealizado(cliente4, p, servInhumar, d.getFechaEntierro());
            }
        }
    }

    // MÉTODO CLAVE: Asegura que el texto cumpla con "Mayúscula al inicio de cada palabra"
    private String formatProperly(String text) {
        if (text == null || text.isBlank()) return "";
        return Arrays.stream(text.trim().split("\\s+"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    private Cliente createClienteRandom(Role role) {
        String nombreRaw = NOMBRES[random.nextInt(NOMBRES.length)];
        String ape1Raw = APELLIDOS[random.nextInt(APELLIDOS.length)];
        String ape2Raw = APELLIDOS[random.nextInt(APELLIDOS.length)];

        String nombre = formatProperly(nombreRaw);
        String apellidos = formatProperly(ape1Raw + " " + ape2Raw);
        String email = nombre.toLowerCase() + "." + ape1Raw.toLowerCase() + System.nanoTime() + "@test.com";

        return clienteRepository.save(Cliente.builder()
                .email(email)
                .password(passwordEncoder.encode("1234"))
                .role(role)
                .nombre(nombre)
                .apellidos(apellidos)
                .dni(getRandomDni())
                .telefono(getRandomMobilePhone())
                .direccion(getRandomAddress())
                .build());
    }

    private Difunto createDifuntoRandom(Parcela parcela, boolean esAntiguo) {
        int offsetAnios = esAntiguo ? (10 + random.nextInt(15)) : 0;

        LocalDate fechaNac = LocalDate.now().minusYears(70 + random.nextInt(20) + offsetAnios);
        LocalDate fechaDef = LocalDate.now().minusYears(offsetAnios).minusDays(10 + random.nextInt(100));
        LocalDate fechaEnt = fechaDef.plusDays(2);

        String nombre = formatProperly(NOMBRES[random.nextInt(NOMBRES.length)]);
        String apellidos = formatProperly(APELLIDOS[random.nextInt(APELLIDOS.length)] + " " + APELLIDOS[random.nextInt(APELLIDOS.length)]);

        return difuntoRepository.save(Difunto.builder()
                .nombre(nombre)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNac)
                .fechaDefuncion(fechaDef)
                .fechaEntierro(fechaEnt)
                .mensaje(MENSAJES_EPITAFIO[random.nextInt(MENSAJES_EPITAFIO.length)])
                .foto(IMG_DIFUNTO)
                .parcela(parcela)
                .build());
    }

    private void createUser(String email, String pass, Role role) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(User.builder().email(email).password(passwordEncoder.encode(pass)).role(role).build());
        }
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

    private void crearConcesionConFactura(Cliente cliente, List<Parcela> parcelas, EstadoConcesion estConcesion, PaymentStatus estPago, int anios) {
        BigDecimal total = BigDecimal.ZERO;
        for (Parcela p : parcelas) total = total.add(BigDecimal.valueOf(p.getZona().getPrecioUnitario()));

        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now().minusYears(random.nextInt(5)))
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

        Facturacion factura = facturacionRepository.save(Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("CON-" + System.nanoTime())
                .fechaEmision(LocalDateTime.now())
                .importe(total)
                .pagada(estPago == PaymentStatus.COMPLETADO)
                .cliente(cliente)
                .build());

        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(estPago)
                .concesion(concesion)
                .factura(factura)
                .build());
    }

    private void crearConcesionVencida(Cliente cliente, List<Parcela> parcelas) {
        BigDecimal total = BigDecimal.valueOf(1200.00);
        Concesion concesion = concesionRepository.save(Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now().minusYears(51))
                .fechaCaducidad(LocalDate.now().minusYears(1))
                .precio(total)
                .vencido(true)
                .estado(EstadoConcesion.VENCIDA)
                .build());

        for (Parcela p : parcelas) {
            p.setConcesion(concesion);
            parcelaRepository.save(p);
        }

        Facturacion factura = facturacionRepository.save(Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("OLD-" + System.nanoTime())
                .fechaEmision(LocalDateTime.now().minusYears(51))
                .importe(total)
                .pagada(true)
                .cliente(cliente)
                .build());

        pagoRepository.save(Pago.builder()
                .referencia(UUID.randomUUID().toString())
                .importe(total)
                .fecha(LocalDateTime.now().minusYears(51))
                .metodo(MetodoPago.TRANSFERENCIA)
                .estado(PaymentStatus.COMPLETADO)
                .concesion(concesion)
                .factura(factura)
                .build());
    }

    private Servicio createServicioIfNotFound(TipoServicio tipo) {
        return servicioRepository.findAll().stream()
                .filter(s -> s.getTipo() == tipo)
                .findFirst()
                .orElseGet(() -> servicioRepository.save(Servicio.builder().tipo(tipo).build()));
    }

    private void createTarifa(Cementerio cem, Servicio servicio, Double precio) {
        Integer anio = LocalDate.now().getYear();
        tarifaRepository.save(Tarifa.builder()
                .cementerio(cem)
                .servicio(servicio)
                .precio(BigDecimal.valueOf(precio))
                .anio(anio)
                .activo(true)
                .build());
    }

    private void createFacturacionYServicioRealizado(Cliente cliente, Parcela parcela, Servicio servicio, LocalDate fecha) {
        BigDecimal precioServicio = BigDecimal.valueOf(150.0);
        Facturacion factura = facturacionRepository.save(Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .numeroFactura("SERV-" + System.nanoTime())
                .fechaEmision(fecha.atStartOfDay())
                .importe(precioServicio)
                .pagada(true)
                .cliente(cliente)
                .build());

        servicioRealizadoRepository.save(ServicioRealizado.builder()
                .precio(precioServicio)
                .fechaRealizacion(fecha)
                .servicio(servicio)
                .factura(factura)
                .parcela(parcela)
                .estado(EstadoServicio.REALIZADO)
                .build());
    }

    private String getRandomDni() {
        int num = random.nextInt(90000000) + 10000000;
        return num + "Z";
    }

    private String getRandomMobilePhone() {
        return "6" + String.format("%08d", random.nextInt(100000000));
    }

    private String getRandomAddress() {
        return CALLES[random.nextInt(CALLES.length)] + " " + (random.nextInt(100) + 1);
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
                        } catch (Exception ignored) {
                        }
                    }
                    localidadRepository.saveAll(batch);
                }
            }
        }
    }

    private Localidad buscarLocalidad(String nombre, Long provId) {
        return localidadRepository.findAll().stream()
                .filter(l -> l.getNombre().equalsIgnoreCase(nombre) && l.getProvincia().getId().equals(provId))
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