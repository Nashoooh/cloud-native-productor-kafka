package com.example.productor_kafka.controller;

import com.example.productor_kafka.service.VehiculoSimuladorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST para gestionar el productor de Kafka
 */
@RestController
@RequestMapping("/api/productor")
@Slf4j
public class ProductorController {

    @Autowired
    private VehiculoSimuladorService simuladorService;

    /**
     * Inicia la simulación de vehículos
     */
    @PostMapping("/iniciar")
    public ResponseEntity<Map<String, Object>> iniciarSimulacion() {
        Map<String, Object> response = new HashMap<>();
        try {
            simuladorService.iniciarSimulacion();
            response.put("mensaje", "Simulación iniciada correctamente");
            response.put("activo", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al iniciar simulación", e);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Detiene la simulación de vehículos
     */
    @PostMapping("/detener")
    public ResponseEntity<Map<String, Object>> detenerSimulacion() {
        Map<String, Object> response = new HashMap<>();
        try {
            simuladorService.detenerSimulacion();
            response.put("mensaje", "Simulación detenida correctamente");
            response.put("activo", false);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al detener simulación", e);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Consulta el estado de la simulación
     */
    @GetMapping("/estado")
    public ResponseEntity<Map<String, Object>> getEstado() {
        Map<String, Object> response = new HashMap<>();
        response.put("activo", simuladorService.isActivo());
        response.put("vehiculos", simuladorService.getEstadoVehiculos());
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de salud
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("servicio", "Productor Kafka - Ubicaciones y Horarios");
        return ResponseEntity.ok(response);
    }
}
