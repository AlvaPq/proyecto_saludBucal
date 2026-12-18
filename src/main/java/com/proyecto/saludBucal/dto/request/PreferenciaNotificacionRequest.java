
package com.proyecto.saludBucal.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PreferenciaNotificacionRequest {

    @NotNull(message = "Debe indicar si desea recibir recordatorios")
    private Boolean recibirRecordatorios;
}
