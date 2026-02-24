package com.example.productor_kafka.service;

import com.example.productor_kafka.model.UbicacionVehiculo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Servicio para publicar mensajes de ubicaciones a Kafka
 */
@Service
@Slf4j
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, UbicacionVehiculo> ubicacionKafkaTemplate;

    @Value("${kafka.topic.ubicaciones}")
    private String ubicacionesTopic;

    /**
     * Envía una ubicación de vehículo al tópico de Kafka
     */
    public void enviarUbicacion(UbicacionVehiculo ubicacion) {
        CompletableFuture<SendResult<String, UbicacionVehiculo>> future = 
            ubicacionKafkaTemplate.send(ubicacionesTopic, ubicacion.getVehiculoId(), ubicacion);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✓ Ubicación enviada: Vehículo={}, Lat={}, Lon={}, Offset={}", 
                    ubicacion.getVehiculoId(), 
                    ubicacion.getLatitud(), 
                    ubicacion.getLongitud(),
                    result.getRecordMetadata().offset());
            } else {
                log.error("✗ Error enviando ubicación: Vehículo={}, Error={}", 
                    ubicacion.getVehiculoId(), 
                    ex.getMessage());
            }
        });
    }
}
