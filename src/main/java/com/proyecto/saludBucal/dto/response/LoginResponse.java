
package com.proyecto.saludBucal.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String token;
    private String tipo;
    private Integer id;
    private String username;
    private String nombreCompleto;
    private String rol;
    private Integer odontologoId;
}
