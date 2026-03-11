package com.hospital.ehrbase.composition.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO para respuesta de composición BMI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BmiResponse {
    
    private UUID compositionId;
    private UUID ehrId;
    private Double weight;
    private Double height;
    private Double bmi;
    private String interpretation; // "Bajo peso", "Normal", "Sobrepeso", "Obesidad"
    private String status;
    private String message;
    
    /**
     * Constructor para respuestas de error
     */
    public BmiResponse(String message) {
        this.status = "error";
        this.message = message;
    }
    
    /**
     * Constructor para respuestas exitosas
     */
    public static BmiResponse success(UUID compositionId, UUID ehrId, Double weight, Double height, Double bmi, String interpretation) {
        BmiResponse response = new BmiResponse();
        response.setCompositionId(compositionId);
        response.setEhrId(ehrId);
        response.setWeight(weight);
        response.setHeight(height);
        response.setBmi(bmi);
        response.setInterpretation(interpretation);
        response.setStatus("success");
        response.setMessage("BMI composition created successfully");
        return response;
    }
}
