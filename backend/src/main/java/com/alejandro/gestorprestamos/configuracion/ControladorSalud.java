package com.alejandro.gestorprestamos.configuracion;

import java.util.Map;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;



@RestController 
public class ControladorSalud {

    @GetMapping("/api/v1/health")    
    public Map<String, String> comprobarSalud() {
        return Map.of("estado", "Activo");
    }

}
