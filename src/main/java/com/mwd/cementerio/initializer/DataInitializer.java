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

    private final String[] NOMBRES = {"Juan", "Maria", "Jose", "Ana", "Pedro", "Lucia", "Carlos", "Elena", "Miguel", "Sofia", "David", "Laura", "Antonio", "Carmen", "Francisco", "Isabel", "Manuel", "Rosa", "Rafael", "Dolores"};
    private final String[] APELLIDOS = {"Garcia", "Lopez", "Martinez", "Sanchez", "Perez", "Gomez", "Ruiz", "Hernandez", "Diaz", "Moreno", "Muñoz", "Alvarez", "Romero", "Alonso", "Fernandez", "Jimenez"};
    private final String[] CALLES = {"Calle Mayor", "Avenida Espana", "Calle Real", "Paseo Constitucion", "Calle Ancha", "Avenida Parque", "Plaza Nueva", "Calle Granada", "Avenida Andalucia", "Calle Sevilla"};
    private final String[] MENSAJES_EPITAFIO = {"Siempre en nuestro recuerdo", "Descansa en paz", "Tu familia no te olvida", "Amado padre y esposo", "Recuerdo eterno", "En el cielo nos encontraremos", "Hasta siempre", "Nunca te olvidaremos"};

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
            // Admin
            createUser("admin@admin.com", "admin", roleAdmin);

            // 1 Ayuntamiento
            Ayuntamiento ayto1 = createAyuntamientoRandom("Ayuntamiento de Ubeda", "Ubeda", 23L, roleAyto);

            // 1 Cementerio
            Cementerio cem1 = createCementerioRandom("Cementerio San Gines", ayto1);

            // Servicios globales
            Servicio servInhumar = createServicioIfNotFound(TipoServicio.INHUMAR);
            Servicio servExhumar = createServicioIfNotFound(TipoServicio.EXHUMAR);

            // 3 Zonas (una de cada tipo)
            Zona zonaTumbas = createZona(cem1, "Zona de Tumbas", TipoZona.TUMBAS, 3500.0);
            Zona zonaNichos = createZona(cem1, "Zona de Nichos", TipoZona.NICHOS, 1500.0);
            Zona zonaCriptas = createZona(cem1, "Zona de Criptas", TipoZona.CRIPTA, 12000.0);

            // Parcelas TUMBAS con coordenadas en porcentajes
            Parcela tumbaP1 = createParcelaEspecifica(zonaTumbas, 6.40, 70.67, 12.24, 3.49, 4);
            Parcela tumbaP2 = createParcelaEspecifica(zonaTumbas, 1.91, 46.69, 11.00, 4.51, 4);

            // Parcelas NICHOS con coordenadas en porcentajes
            Parcela nichoP1 = createParcelaEspecifica(zonaNichos, 15.07, 5.84, 2.01, 5.52, 1);
            Parcela nichoP2 = createParcelaEspecifica(zonaNichos, 55.03, 11.95, 2.79, 4.80, 1);

            // Parcelas CRIPTAS con coordenadas en porcentajes
            Parcela criptaP1 = createParcelaEspecifica(zonaCriptas, 57.51, 81.72, 10.22, 14.54, 4);
            Parcela criptaP2 = createParcelaEspecifica(zonaCriptas, 40.01, 66.60, 27.26, 5.23, 4);

            // Tarifas
            createTarifa(cem1, servInhumar, 350.00);
            createTarifa(cem1, servExhumar, 500.00);

            // Clientes y Concesiones

            // Cliente 1: Tumba P1
            Cliente cliente1 = createClienteRandom(roleCliente);
            Concesion conc1 = crearConcesionConFactura(cliente1,
                    List.of(tumbaP1),
                    EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 50);

            // Cliente 2: Tumba P2
            Cliente cliente2 = createClienteRandom(roleCliente);
            Concesion conc2 = crearConcesionConFactura(cliente2,
                    List.of(tumbaP2),
                    EstadoConcesion.PENDIENTE_PAGO, PaymentStatus.PENDIENTE, 25);

            // Cliente 3: Nicho P1
            Cliente cliente3 = createClienteRandom(roleCliente);
            Concesion conc3 = crearConcesionConFactura(cliente3,
                    List.of(nichoP1),
                    EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 30);

            // Cliente 4: Nicho P2
            Cliente cliente4 = createClienteRandom(roleCliente);
            Concesion conc4 = crearConcesionConFactura(cliente4,
                    List.of(nichoP2),
                    EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 40);

            // Cliente 5: Cripta P1
            Cliente cliente5 = createClienteRandom(roleCliente);
            Concesion conc5 = crearConcesionConFactura(cliente5,
                    List.of(criptaP1),
                    EstadoConcesion.ACTIVA, PaymentStatus.COMPLETADO, 99);

            // Cliente 6: Cripta P2 (vencida)
            Cliente cliente6 = createClienteRandom(roleCliente);
            Concesion conc6 = crearConcesionVencida(cliente6, List.of(criptaP2));

            // Difuntos en algunas parcelas
            Difunto difunto1 = createDifuntoRandom(tumbaP1, false);
            createFacturacionYServicioRealizado(cliente1, tumbaP1, servInhumar, difunto1.getFechaEntierro());

            Difunto difunto2 = createDifuntoRandom(nichoP1, false);
            createFacturacionYServicioRealizado(cliente3, nichoP1, servInhumar, difunto2.getFechaEntierro());

            Difunto difunto3 = createDifuntoRandom(criptaP1, true);
            createFacturacionYServicioRealizado(cliente5, criptaP1, servInhumar, difunto3.getFechaEntierro());
        }
    }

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

    private Parcela createParcelaEspecifica(Zona zona, Double x, Double y, Double ancho, Double alto, int capacidad) {
        return parcelaRepository.save(Parcela.builder()
                .coordenadaX(x)
                .coordenadaY(y)
                .ancho(ancho)
                .alto(alto)
                .capacidad(capacidad)
                .foto(getRandomImage(IMGS_PARCELA))
                .zona(zona)
                .build());
    }

    private Concesion crearConcesionConFactura(Cliente cliente, List<Parcela> parcelas, EstadoConcesion estConcesion, PaymentStatus estPago, int anios) {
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

        return concesion;
    }

    private Concesion crearConcesionVencida(Cliente cliente, List<Parcela> parcelas) {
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

        return concesion;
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
        BigDecimal precioServicio = BigDecimal.valueOf(150.0 + random.nextInt(200));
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