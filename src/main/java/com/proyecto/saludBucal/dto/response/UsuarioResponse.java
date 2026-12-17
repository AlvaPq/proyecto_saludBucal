
package com.proyecto.saludBucal.dto.response;
import com.proyecto.saludBucal.entity.Rol;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsuarioResponse {

    private Integer id;
    private String username;
    private String nombreCompleto;
    private Rol rol;
    private Boolean activo;
    private Integer odontologoId;
    private Integer pacienteId;
}
