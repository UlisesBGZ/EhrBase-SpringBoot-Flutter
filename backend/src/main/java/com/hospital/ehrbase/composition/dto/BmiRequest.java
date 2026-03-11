package com.hospital.ehrbase.composition.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO para solicitud de creación de composición BMI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BmiRequest {
    
    @NotNull(message = "EHR ID es requerido")
    private UUID ehrId;
    
    @NotNull(message = "El peso es requerido")
    @Positive(message = "El peso debe ser un valor positivo")
    private Double weight; // en kilogramos
    
    @NotNull(message = "La altura es requerida")
    @Positive(message = "La altura debe ser un valor positivo")
    private Double height; // en centímetros
}
