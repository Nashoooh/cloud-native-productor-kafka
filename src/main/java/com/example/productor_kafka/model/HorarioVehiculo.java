package com.example.productor_kafka.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Modelo de datos para los horarios de vehículos
 * Este DTO se publicará en el tópico "horarios"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorarioVehiculo {
    
    private String vehiculoId;
    
    private String placaVehiculo;
    
    private String paradaId;
    
    private String nombreParada;
    
    private String direccionParada;
    
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime horarioEstimado;
    
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime horarioReal;
    
    private Integer retrasoMinutos; // positivo = retraso, negativo = adelanto
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String ruta;
    
    private Integer secuenciaParada;
    
    private String estado; // ESTIMADO, LLEGANDO, LLEGADO, PASADO
}
