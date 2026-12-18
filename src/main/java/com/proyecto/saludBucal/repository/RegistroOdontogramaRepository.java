
package com.proyecto.saludBucal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.saludBucal.entity.RegistroOdontograma;

@Repository
public interface RegistroOdontogramaRepository extends JpaRepository<RegistroOdontograma, Integer> {

    List<RegistroOdontograma>
    findByPaciente_IdOrderByFechaDescIdDesc(Integer pacienteId);
    List<RegistroOdontograma>
    findByPaciente_IdAndNumeroPiezaOrderByFechaDescIdDesc(
            Integer pacienteId, Integer numeroPieza);

List<RegistroOdontograma>
findByPaciente_IdAndOdontologo_IdOrderByFechaDescIdDesc(
        Integer pacienteId, Integer odontologoId);
List<RegistroOdontograma>
findByPaciente_IdAndNumeroPiezaAndOdontologo_IdOrderByFechaDescIdDesc(
        Integer pacienteId, Integer numeroPieza, Integer odontologoId);

}
