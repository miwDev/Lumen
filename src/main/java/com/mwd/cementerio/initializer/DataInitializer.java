package com.mwd.cementerio.initializer;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println("--- INICIANDO CARGA DE DATOS MAESTRA ---");

        // 1. ROLES
        createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 2. GEOGRAFÍA
        if (provinciaRepository.count() == 0) {
            Provincia jaen = Provincia.builder().id(23L).nombre("Jaén").build();
            provinciaRepository.save(jaen);

            Localidad ubeda = Localidad.builder().id(23092L).nombre("Úbeda").provincia(jaen).build();
            Localidad baeza = Localidad.builder().id(23009L).nombre("Baeza").provincia(jaen).build();
            localidadRepository.saveAll(List.of(ubeda, baeza));
        }

        // 3. AYUNTAMIENTO DE ÚBEDA
        if (!userRepository.existsByEmail("admin@ubeda.com")) {
            Localidad ubeda = localidadRepository.findByNombre("Úbeda").orElseThrow();

            Ayuntamiento aytoUbeda = Ayuntamiento.builder()
                    .email("admin@ubeda.com")
                    .password(passwordEncoder.encode("1234"))
                    .role(roleAyto)
                    .nombre("Ayuntamiento de Úbeda")
                    .telefono("600111222")
                    .direccion("Plaza Vázquez de Molina, 1")
                    .localidad(ubeda)
                    .build();
            ayuntamientoRepository.save(aytoUbeda);

            // 4. CEMENTERIO SAN NICASIO (Ahora con mapa!)
            Cementerio cemUbeda = Cementerio.builder()
                    .nombre("Cementerio San Nicasio")
                    .telefono("653750001")
                    .direccion("Carretera de Vilches, S/N")
                    .ayuntamiento(aytoUbeda)
                    .mapaUrl("assets/maps/san_nicasio_map.jpg") // Nueva propiedad
                    .build();
            cementerioRepository.save(cemUbeda);

            // 5. ZONAS
            Zona zonaPatio4 = createZona("Patio Cuarto (Nichos)", TipoZona.NICHOS, cemUbeda);
            Zona zonaSanMiguel = createZona("Patio San Miguel (Tumbas)", TipoZona.TUMBAS, cemUbeda);

            // 6. CLIENTE: JUAN EL "COMPRADOR"
            Cliente clienteJuan = Cliente.builder()
                    .email("juan@cliente.com")
                    .password(passwordEncoder.encode("1234"))
                    .role(roleCliente)
                    .nombre("Juan")
                    .apellidos("García Pérez")
                    .dni("12345678Z")
                    .telefono("666777888")
                    .build();
            clienteRepository.save(clienteJuan);

            // 7. CONCESIÓN (Juan compra un nicho)
            Concesion concesionJuan = Concesion.builder()
                    .cliente(clienteJuan)
                    .fechaCompra(LocalDate.now().minusYears(1))
                    .fechaCaducidad(LocalDate.now().plusYears(49))
                    .precio(new BigDecimal("1500.00"))
                    .vencido(false)
                    .build();
            concesionRepository.save(concesionJuan);

            // 8. PARCELAS

            // 8.1 Parcela ocupada por la concesión de Juan
            Parcela parcelaJuan = Parcela.builder()
                    .coordenadaX(10.5)
                    .coordenadaY(20.0)
                    .capacidad(3)
                    .foto("nicho_juan.jpg")
                    .zona(zonaPatio4)
                    .concesion(concesionJuan) // Ocupada
                    .build();
            parcelaRepository.save(parcelaJuan);

            // 8.2 Difuntos en la parcela de Juan
            Difunto abuelo = Difunto.builder()
                    .nombre("Antonio")
                    .apellidos("García López")
                    .mensaje("Recuerdo de tus nietos")
                    .nacimientoYear(1930)
                    .defuncionYear(2020)
                    .fechaEntierro(LocalDate.of(2020, 2, 15))
                    .parcela(parcelaJuan)
                    .build();
            difuntoRepository.save(abuelo);

            // 8.3 Parcelas Libres (Para probar tus CRUDs de asignar concesión luego)
            createParcelasLibres(zonaPatio4, 5); // 5 Nichos libres
            createParcelasLibres(zonaSanMiguel, 3); // 3 Tumbas libres

            System.out.println("--- DATOS DE ÚBEDA CARGADOS EXITOSAMENTE ---");
        }
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private Zona createZona(String nombre, TipoZona tipo, Cementerio cem) {
        return zonaRepository.save(Zona.builder()
                .nombre(nombre)
                .tipo(tipo)
                .cementerio(cem)
                .build());
    }

    private void createParcelasLibres(Zona zona, int cantidad) {
        for (int i = 1; i <= cantidad; i++) {
            Parcela p = Parcela.builder()
                    .coordenadaX((double) i * 15)
                    .coordenadaY((double) i * 10)
                    .capacidad(zona.getTipo() == TipoZona.NICHOS ? 4 : 2)
                    .foto("foto_libre_" + i + ".jpg")
                    .zona(zona)
                    .concesion(null) // LIBRE
                    .build();
            parcelaRepository.save(p);
        }
    }
}