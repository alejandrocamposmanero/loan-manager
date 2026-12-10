package com.alejandro.gestorprestamos.configuracion.api;

import java.time.Instant;
import java.util.List;

public record ErrorApi (
    Instant timestamp,
    int status,
    String codigo,
    String mensaje,
    String ruta,
    String correlationId,
    List<String> erroresCampos
) {
}
