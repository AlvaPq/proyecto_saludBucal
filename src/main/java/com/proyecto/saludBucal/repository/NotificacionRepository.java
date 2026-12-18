package com.proyecto.saludBucal.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.proyecto.saludBucal.entity.Notificacion;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {
    List<Notificacion> findByUsuario_IdOrderByFechaCreacionDesc(Integer usuarioId);
    boolean existsByCita_Id(Integer citaId);
    List<Notificacion> findByUsuario_IdAndLeidaFalseOrderByFechaCreacionDesc(Integer usuarioId);
    Optional<Notificacion> findByIdAndUsuario_Id(Integer id, Integer usuarioId);
    List<Notificacion> findByCita_Id(Integer citaId);
}
