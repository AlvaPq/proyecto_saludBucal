package com.proyecto.saludBucal.config;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.proyecto.saludBucal.entity.Atencion;
import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.AtencionRepository;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.OdontologoRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PacienteRepository pacienteRepository;
    private final OdontologoRepository odontologoRepository;
    private final CitaRepository citaRepository;
    private final AtencionRepository atencionRepository;

    @Bean
    public CommandLineRunner inicializarDatos() {
        return args -> {
            // 1. Odontólogos del staff
            crearOdontologoSiNoExiste("10293847", "Carlos Alberto", "Mendoza Vargas");
            crearOdontologoSiNoExiste("48596071", "Ana Patricia", "Torres Linares");
            crearOdontologoSiNoExiste("32819045", "Roberto Luis", "Vega Morales");
            crearOdontologoSiNoExiste("51209384", "Elena Sofía", "Paredes Quiroz");

            List<Odontologo> odontologos = odontologoRepository.findAll();

            // 2. Usuarios por rol (Admin, Recepcionista y Odontólogo)
            crearUsuarioSiNoExiste("admin", "Admin123*", "Administrador General", Rol.ADMIN, null);
            crearUsuarioSiNoExiste("recepcion", "Recepcion123*", "Laura Recepción", Rol.RECEPCIONISTA, null);
            if (!odontologos.isEmpty()) {
                crearUsuarioSiNoExiste(
                        "odontologo1",
                        "Odonto123*",
                        "Dr. " + odontologos.get(0).getNombres() + " " + odontologos.get(0).getApellidos(),
                        Rol.ODONTOLOGO,
                        odontologos.get(0)
                );
            }

            // 3. Pacientes de prueba
            crearPacienteSiNoExiste("72819345", "Luciana", "Ramos Paredes", 28);
            crearPacienteSiNoExiste("09876543", "Miguel Angel", "Castro Soto", 42);
            crearPacienteSiNoExiste("45678901", "Valeria Sofía", "Benítez Ríos", 22);
            crearPacienteSiNoExiste("60192837", "Jorge Luis", "Huamán Chávez", 35);
            crearPacienteSiNoExiste("81920394", "Carmen Rosa", "Quispe Mamani", 54);

            List<Paciente> pacientes = pacienteRepository.findAll();

            // 4. Citas de demostración
            if (pacientes.size() >= 4 && odontologos.size() >= 3 && citaRepository.count() == 0) {
                log.info("Cargando citas de demostración...");
                citaRepository.save(Cita.builder()
                        .fecha(LocalDate.now().plusDays(1))
                        .hora(LocalTime.of(9, 0))
                        .estado(EstadoCita.PROGRAMADA)
                        .paciente(pacientes.get(0))
                        .odontologo(odontologos.get(0))
                        .build());

                citaRepository.save(Cita.builder()
                        .fecha(LocalDate.now().plusDays(2))
                        .hora(LocalTime.of(11, 30))
                        .estado(EstadoCita.PROGRAMADA)
                        .paciente(pacientes.get(1))
                        .odontologo(odontologos.get(1))
                        .build());

                citaRepository.save(Cita.builder()
                        .fecha(LocalDate.now().plusDays(3))
                        .hora(LocalTime.of(15, 0))
                        .estado(EstadoCita.PROGRAMADA)
                        .paciente(pacientes.get(2))
                        .odontologo(odontologos.get(2))
                        .build());

                citaRepository.save(Cita.builder()
                        .fecha(LocalDate.now().minusDays(2))
                        .hora(LocalTime.of(10, 0))
                        .estado(EstadoCita.ATENDIDA)
                        .paciente(pacientes.get(3))
                        .odontologo(odontologos.get(0))
                        .build());

                citaRepository.save(Cita.builder()
                        .fecha(LocalDate.now().minusDays(5))
                        .hora(LocalTime.of(16, 30))
                        .estado(EstadoCita.CANCELADA)
                        .paciente(pacientes.get(0))
                        .odontologo(odontologos.get(1))
                        .build());
            }

            // 5. Atenciones clínicas de historial
            if (pacientes.size() >= 4 && atencionRepository.count() == 0) {
                log.info("Cargando atenciones clínicas de demostración...");
                atencionRepository.save(Atencion.builder()
                        .fecha(LocalDate.now().minusDays(15))
                        .diagnostico("Caries dental profunda en pieza 4.6 y gingivitis leve marginal.")
                        .tratamiento("Profilaxis dental ultrasónica y curación con resina fotocurable.")
                        .paciente(pacientes.get(0))
                        .build());

                atencionRepository.save(Atencion.builder()
                        .fecha(LocalDate.now().minusDays(6))
                        .diagnostico("Pulpitis irreversible sintomática en molar 3.6.")
                        .tratamiento("Tratamiento biomecánico de conductos (endodoncia) y sellado provisional.")
                        .paciente(pacientes.get(1))
                        .build());

                atencionRepository.save(Atencion.builder()
                        .fecha(LocalDate.now().minusDays(20))
                        .diagnostico("Maloclusión clase I con apiñamiento anteroinferior moderado.")
                        .tratamiento("Toma de impresiones diagnósticas y colocación de brackets.")
                        .paciente(pacientes.get(2))
                        .build());
            }
        };
    }

    private void crearUsuarioSiNoExiste(
            String username,
            String rawPassword,
            String nombreCompleto,
            Rol rol,
            Odontologo odontologo) {
        if (!usuarioRepository.existsByUsername(username)) {
            usuarioRepository.save(Usuario.builder()
                    .username(username)
                    .password(passwordEncoder.encode(rawPassword))
                    .nombreCompleto(nombreCompleto)
                    .rol(rol)
                    .odontologo(odontologo)
                    .activo(true)
                    .build());
            log.info("Usuario inicial '{}' ({}) creado correctamente.", username, rol);
        }
    }

    private void crearOdontologoSiNoExiste(String dni, String nombres, String apellidos) {
        if (!odontologoRepository.existsByDni(dni)) {
            odontologoRepository.save(Odontologo.builder()
                    .dni(dni)
                    .nombres(nombres)
                    .apellidos(apellidos)
                    .build());
        }
    }

    private void crearPacienteSiNoExiste(String dni, String nombres, String apellidos, Integer edad) {
        if (!pacienteRepository.existsByDni(dni)) {
            pacienteRepository.save(Paciente.builder()
                    .dni(dni)
                    .nombre(nombres)
                    .apellidos(apellidos)
                    .edad(edad)
                    .build());
        }
    }
}
