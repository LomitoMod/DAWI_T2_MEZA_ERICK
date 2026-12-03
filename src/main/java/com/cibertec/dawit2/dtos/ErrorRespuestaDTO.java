package com.cibertec.dawit2.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

// formato parecido al ErrorResponse del swagger
// timestamp, status, error, message, path
@Getter
@AllArgsConstructor
public class ErrorRespuestaDTO {

    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<ErrorCampoDTO> errores;
}
