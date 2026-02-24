package com.example.productor_kafka.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Modelo de datos para las ubicaciones de vehículos
 * Este DTO se publicará en el tópico "ubicaciones_vehiculos"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UbicacionVehiculo {
    
    private String vehiculoId;
    
    private String placaVehiculo;
    
    private Double latitud;
    
    private Double longitud;
    
    private Double velocidad; // km/h
    
    private String direccion;
    
    private String ciudad;
    
    private String estado; // EN_RUTA, DETENIDO, EN_PARADA
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String conductor;
    
    private Integer pasajeros;
    
    private String ruta; // Nombre o ID de la ruta
}
