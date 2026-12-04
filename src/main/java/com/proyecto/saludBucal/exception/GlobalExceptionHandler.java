package com.proyecto.saludBucal.exception;
import java.time.LocalDateTime;
import java.util.Map;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import org.springframework.security.access.AccessDeniedException;

import com.proyecto.saludBucal.dto.response.ErrorResponse;



@RestControllerAdvice
public class GlobalExceptionHandler {

   
    @ExceptionHandler(DniDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarDniDuplicado(
            DniDuplicadoException ex) {

        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflicto")
                .mensaje(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

  
    @ExceptionHandler(PacienteNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarPacienteNoEncontrado(
            PacienteNoEncontradoException ex) {

        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("No encontrado")
                .mensaje(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidaciones(
            MethodArgumentNotValidException ex) {
        Map<String, String> detalles = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (mensajeAnterior, mensajeNuevo) -> mensajeAnterior
                ));

        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Error de validación")
                .mensaje("Los datos enviados no son válidos")
                .detalles(detalles)
                .build();
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> manejarViolacionDeRestricciones(
            ConstraintViolationException ex) {

        Map<String, String> detalles = ex.getConstraintViolations()
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (anterior, nuevo) -> anterior
                ));

        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Error de validación")
                .mensaje("Los datos enviados no son válidos")
                .detalles(detalles)
                .build();
        return ResponseEntity.badRequest().body(error);
    }
    @ExceptionHandler(OdontologoDniDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarOdontologoDniDuplicado(
            OdontologoDniDuplicadoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflicto")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(OdontologoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarOdontologoNoEncontrado(
            OdontologoNoEncontradoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("No encontrado")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    @ExceptionHandler(CitaNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> manejarCitaNoEncontrada(
            CitaNoEncontradaException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Cita no encontrada")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(HorarioOcupadoException.class)
    public ResponseEntity<ErrorResponse> manejarHorarioOcupado(
            HorarioOcupadoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Horario ocupado")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(EstadoCitaInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarEstadoCitaInvalido(
            EstadoCitaInvalidoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Estado de cita inválido")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(FechaCitaInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarFechaCitaInvalida(
            FechaCitaInvalidaException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Fecha inválida")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarUsuarioNoEncontrado(
            UsuarioNoEncontradoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Usuario no encontrado")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarUsuarioDuplicado(
            UsuarioDuplicadoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Usuario duplicado")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ReglaUsuarioException.class)
    public ResponseEntity<ErrorResponse> manejarReglaUsuario(
            ReglaUsuarioException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflicto de usuario")
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, Object>> manejarCredencialesInvalidas(
            CredencialesInvalidasException ex) {

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("status", 401);
        respuesta.put("error", "No autorizado");
        respuesta.put("mensaje", ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error("Acceso denegado")
                .mensaje("El usuario no tiene permisos para esta operación.")
                .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarExcepcionGeneral(Exception ex) {
        ErrorResponse error = ErrorResponse.builder()
                .fecha(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Error interno del servidor")
                .mensaje("Ocurrió un error inesperado")
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}