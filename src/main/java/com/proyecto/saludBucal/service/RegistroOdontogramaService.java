
package com.proyecto.saludBucal.service;

import java.util.List;

import com.proyecto.saludBucal.dto.request.RegistroOdontogramaRequest;
import com.proyecto.saludBucal.dto.response.RegistroOdontogramaResponse;

public interface RegistroOdontogramaService {

    RegistroOdontogramaResponse registrar( RegistroOdontogramaRequest request);
    List<RegistroOdontogramaResponse> listarPorPaciente(
            Integer pacienteId);
    List<RegistroOdontogramaResponse> listarEvolucionPieza(
            Integer pacienteId,
            Integer numeroPieza);
}
