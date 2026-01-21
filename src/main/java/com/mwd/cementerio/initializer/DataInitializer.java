package com.mwd.cementerio.initializer;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AyuntamientoRepository ayuntamientoRepository;
    private final ClienteRepository clienteRepository;
    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Importante: asegura que todas las operaciones de DB se traten como una sola transacción
    public void run(String... args) {

        // 1. CREAR ROLES (Si no existen)
        // Usamos los nombres exactos que buscas en tus servicios: "AYUNTAMIENTO" y "CLIENTE"
        createRoleIfNotFound("ADMIN");
        createRoleIfNotFound("AYUNTAMIENTO");
        createRoleIfNotFound("CLIENTE");

        // 2. CREAR DATOS GEOGRÁFICOS (Necesarios para crear un Ayuntamiento)
        // Comprobamos si hay provincias para no duplicar datos al reiniciar
        if (provinciaRepository.count() == 0) {
            // Creamos Jaén
            Provincia jaen = Provincia.builder()
                    .id(23L) // ID manual para coincidir con códigos postales si quieres
                    .nombre("Jaén")
                    .build();
            provinciaRepository.save(jaen);

            // Creamos Úbeda vinculada a Jaén
            Localidad ubeda = Localidad.builder()
                    .id(23092L)
                    .nombre("Úbeda")
                    .provincia(jaen)
                    .build();
            localidadRepository.save(ubeda);

            System.out.println("--> Geografía inicializada: Jaén / Úbeda");
        }

        // 3. CREAR USUARIO AYUNTAMIENTO DE PRUEBA
        // Verificamos por email para no duplicar
        if (!userRepository.existsByEmail("admin@ubeda.com")) {
            Role rolAyto = roleRepository.findByName("AYUNTAMIENTO")
                    .orElseThrow(() -> new RuntimeException("Error: Rol AYUNTAMIENTO no encontrado"));

            // Obtenemos la localidad que acabamos de crear (la primera que pille)
            Localidad localidad = localidadRepository.findAll().get(0);

            // Usamos el constructor de Ayuntamiento. Gracias a la herencia, esto rellena también la tabla 'User'
            Ayuntamiento ayto = new Ayuntamiento();
            // -- Campos de User --
            ayto.setEmail("admin@ubeda.com");
            ayto.setPassword(passwordEncoder.encode("1234")); // ¡Clave cifrada para que el login funcione!
            ayto.setRole(rolAyto);

            // -- Campos de Ayuntamiento --
            ayto.setNombre("Ayuntamiento de Úbeda");
            ayto.setTelefono("600123456"); // Debe cumplir tu @Pattern de teléfono
            ayto.setDireccion("Plaza Vázquez de Molina, s/n");
            ayto.setLocalidad(localidad);

            ayuntamientoRepository.save(ayto);
            System.out.println("--> Usuario creado: admin@ubeda.com (Pass: 1234)");
        }

        // 4. CREAR USUARIO CLIENTE DE PRUEBA
        if (!userRepository.existsByEmail("cliente@test.com")) {
            Role rolCliente = roleRepository.findByName("CLIENTE")
                    .orElseThrow(() -> new RuntimeException("Error: Rol CLIENTE no encontrado"));

            Cliente cliente = new Cliente();
            // -- Campos de User --
            cliente.setEmail("cliente@test.com");
            cliente.setPassword(passwordEncoder.encode("1234"));
            cliente.setRole(rolCliente);

            // -- Campos de Cliente --
            cliente.setNombre("Juan");
            cliente.setApellidos("García Pérez");
            cliente.setDni("12345678Z");
            cliente.setTelefono("666777888");

            clienteRepository.save(cliente);
            System.out.println("--> Usuario creado: cliente@test.com (Pass: 1234)");
        }
    }

    private void createRoleIfNotFound(String name) {
        if (roleRepository.findByName(name).isEmpty()) {
            Role role = new Role();
            role.setName(name);
            roleRepository.save(role);
            System.out.println("--> Rol creado: " + name);
        }
    }
}