package com.mwd.cementerio.initializer;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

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
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // 1. ROLES (Fundamentales para la seguridad)
        createRoleIfNotFound("ADMIN");
        Role roleAyto = createRoleIfNotFound("AYUNTAMIENTO");
        Role roleCliente = createRoleIfNotFound("CLIENTE");

        // 2. GEOGRAFÍA (Jaén, Úbeda y Baeza)
        if (provinciaRepository.count() == 0) {
            Provincia jaen = Provincia.builder().id(23L).nombre("Jaén").build();
            provinciaRepository.save(jaen);

            Localidad ubeda = Localidad.builder().id(23092L).nombre("Úbeda").provincia(jaen).build();
            Localidad baeza = Localidad.builder().id(23009L).nombre("Baeza").provincia(jaen).build();
            localidadRepository.saveAll(List.of(ubeda, baeza));
            System.out.println("--> Geografía creada");
        }

        // 3. AYUNTAMIENTO 1 - ÚBEDA
        if (!userRepository.existsByEmail("admin@ubeda.com")) {
            Localidad ubeda = localidadRepository.findByNombre("Úbeda").orElseThrow();

            Ayuntamiento aytoUbeda = new Ayuntamiento();
            aytoUbeda.setEmail("admin@ubeda.com");
            aytoUbeda.setPassword(passwordEncoder.encode("1234"));
            aytoUbeda.setRole(roleAyto);
            aytoUbeda.setNombre("Ayuntamiento de Úbeda");
            aytoUbeda.setTelefono("600111222"); // Empieza por 6 para validar @Pattern
            aytoUbeda.setDireccion("Plaza Vázquez de Molina, 1"); // Única
            aytoUbeda.setLocalidad(ubeda);
            ayuntamientoRepository.save(aytoUbeda);

            // CEMENTERIO ÚBEDA
            Cementerio cemUbeda = Cementerio.builder()
                    .nombre("Cementerio San Nicasio")
                    .telefono("653750001") // Empieza por 6 para validar @Pattern
                    .direccion("Carretera de Vilches, S/N")
                    .ayuntamiento(aytoUbeda)
                    .build();
            cementerioRepository.save(cemUbeda);

            // ZONAS Y PARCELAS (Úbeda)
            Zona zonaNichos = createZona("Patio Cuarto", TipoZona.NICHOS, cemUbeda);
            createParcelasLibres(zonaNichos, 3); // 3 Parcelas con concesion = null

            System.out.println("--> Ecosistema Úbeda creado");
        }

        // 4. AYUNTAMIENTO 2 - BAEZA
        if (!userRepository.existsByEmail("admin@baeza.com")) {
            Localidad baeza = localidadRepository.findByNombre("Baeza").orElseThrow();

            Ayuntamiento aytoBaeza = new Ayuntamiento();
            aytoBaeza.setEmail("admin@baeza.com");
            aytoBaeza.setPassword(passwordEncoder.encode("1234"));
            aytoBaeza.setRole(roleAyto);
            aytoBaeza.setNombre("Ayuntamiento de Baeza");
            aytoBaeza.setTelefono("600333444");
            aytoBaeza.setDireccion("Pasaje del Cardenal Benavides, 1"); // Única
            aytoBaeza.setLocalidad(baeza);
            ayuntamientoRepository.save(aytoBaeza);

            // CEMENTERIO BAEZA
            Cementerio cemBaeza = Cementerio.builder()
                    .nombre("Cementerio Municipal de Baeza")
                    .telefono("653740001")
                    .direccion("Calle Cementerio, 12")
                    .ayuntamiento(aytoBaeza)
                    .build();
            cementerioRepository.save(cemBaeza);

            // ZONAS Y PARCELAS (Baeza)
            Zona zonaTumbas = createZona("Panteones Viejos", TipoZona.TUMBAS, cemBaeza);
            createParcelasLibres(zonaTumbas, 2);

            System.out.println("--> Ecosistema Baeza creado");
        }

        // 5. CLIENTE DE PRUEBA
        if (!userRepository.existsByEmail("cliente@test.com")) {
            Cliente cliente = new Cliente();
            cliente.setEmail("cliente@test.com");
            cliente.setPassword(passwordEncoder.encode("1234"));
            cliente.setRole(roleCliente);
            cliente.setNombre("Juan");
            cliente.setApellidos("García Pérez");
            cliente.setDni("12345678Z"); // Valida con tu @Pattern
            cliente.setTelefono("666777888");
            clienteRepository.save(cliente);
            System.out.println("--> Cliente de prueba creado");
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
                    .coordenadaX((double) i * 10)
                    .coordenadaY((double) i * 5)
                    .capacidad(2)
                    .foto("foto_parcela_" + i + ".jpg")
                    .zona(zona)
                    .concesion(null) // LIBRE
                    .build();
            parcelaRepository.save(p);
        }
    }
}