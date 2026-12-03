package com.cibertec.dawit2.exceptions;

import com.cibertec.dawit2.dtos.ErrorCampoDTO;
import com.cibertec.dawit2.dtos.ErrorRespuestaDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(LibroNoEncontradoException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarNoEncontrado(
            LibroNoEncontradoException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.NOT_FOUND.value(), "Not Found", ex.getMessage(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(IsbnDuplicadoException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarIsbnDuplicado(
            IsbnDuplicadoException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(SinStockException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarSinStock(
            SinStockException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarStockInsuficiente(
            StockInsuficienteException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.UNPROCESSABLE_ENTITY.value(), "Unprocessable Entity", ex.getMessage(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(CantidadInvalidaException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarCantidadInvalida(
            CantidadInvalidaException ex, HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.BAD_REQUEST.value(), "Bad Request", ex.getMessage(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarValidaciones(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ErrorCampoDTO> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorCampoDTO(error.getField(), error.getDefaultMessage()))
                .toList();
        String mensaje = "Errores de validación: " + errores.stream()
                .map(e -> e.getCampo() + " " + e.getMensaje())
                .reduce((a, b) -> a + ", " + b)
                .orElse("datos inválidos");
        return ResponseEntity.badRequest()
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.BAD_REQUEST.value(), "Bad Request", mensaje,
                        request.getRequestURI(), errores));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorRespuestaDTO> manejarSolicitudInvalida(
            Exception ex, HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.BAD_REQUEST.value(), "Bad Request",
                        "La solicitud no es válida. Verifique el formato del JSON y el tipo de los datos enviados.",
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarRutaNoEncontrada(
            NoResourceFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.NOT_FOUND.value(), "Not Found",
                        "La ruta solicitada no existe: " + request.getRequestURI(),
                        request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarErrorGeneral(
            Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorRespuestaDTO(Instant.now(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error",
                        "Ocurrió un error interno en el servidor",
                        request.getRequestURI(), List.of()));
    }
}
