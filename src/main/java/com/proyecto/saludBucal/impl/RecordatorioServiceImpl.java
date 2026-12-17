
package com.proyecto.saludBucal.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Notificacion;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.NotificacionRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.RecordatorioService;

@Service
@RequiredArgsConstructor
public class RecordatorioServiceImpl implements RecordatorioService {

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionRepository notificacionRepository;

    @Override
    @Transactional
    @Scheduled(cron = "0 * * * * *")
    public void generarRecordatorios() {

        LocalDateTime ahora = LocalDateTime.now();

        List<Cita> citas = citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        EstadoCita.PROGRAMADA,
                        ahora.toLocalDate()
                );
        for (Cita cita : citas) {
            LocalDateTime fechaHoraCita = LocalDateTime.of(
                    cita.getFecha(),
                    cita.getHora()
            );
            LocalDateTime momentoRecordatorio =
                    fechaHoraCita.minusHours(24);
            if (!fechaHoraCita.isAfter(ahora)
                    || momentoRecordatorio.isAfter(ahora)) {
                continue;
            }
            if (notificacionRepository.existsByCita_Id(cita.getId())) {
                continue;
            }
            Optional<Usuario> usuarioOptional =
                    usuarioRepository.findByPaciente_Id(
                            cita.getPaciente().getId() );
            if (usuarioOptional.isEmpty()) {
                continue;
            }
            Usuario usuario = usuarioOptional.get();
            if (!Boolean.TRUE.equals(usuario.getActivo())
                    || !Boolean.TRUE.equals(usuario.getRecibirRecordatorios())) {
                continue;
            }
            Notificacion notificacion = Notificacion.builder()
                    .mensaje("Recordatorio: tienes una cita odontológica programada para el "
                            + cita.getFecha() + " a las " + cita.getHora())
                    .fechaCreacion(ahora)
                    .fechaEnvio(ahora)
                    .leida(false)
                    .cita(cita)
                    .usuario(usuario)
                    .build();
            notificacionRepository.save(notificacion);
        }
    }
}
