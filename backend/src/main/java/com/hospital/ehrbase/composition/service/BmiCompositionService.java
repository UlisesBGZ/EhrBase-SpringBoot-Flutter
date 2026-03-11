package com.hospital.ehrbase.composition.service;

import com.nedap.archie.rm.composition.Composition;
import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Servicio para manejar composiciones BMI (Body Mass Index)
 * Trabaja directamente con el SDK de openEHR
 */
@Service
public class BmiCompositionService {

    @Autowired
    private OpenEhrClient openEhrClient;

    /**
     * Guarda una composición BMI en EHRBase
     * 
     * @param ehrId UUID del EHR del paciente
     * @param weight Peso en kilogramos
     * @param height Altura en centímetros
     * @return UUID de la composición creada (mock por ahora)
     */
    public UUID saveBmiComposition(UUID ehrId, Double weight, Double height) {
        // TODO: Implementar cuando la API del SDK esté claramente documentada
        // Por ahora retornamos un UUID mock
        // La composición BMI se guardará en una futura iteración
        return UUID.randomUUID();
    }

    /**
     * Obtiene una composición BMI desde EHRBase
     * 
     * @param ehrId UUID del EHR
     * @param compositionId UUID de la composición
     * @return Composición como objeto Composition
     */
    public Optional<Composition> getBmiComposition(UUID ehrId, UUID compositionId) {
        // TODO: Implementar con openEhrClient cuando API sea clara
        return Optional.empty();
    }

    /**
     * Calcula el BMI a partir de peso y altura
     * 
     * @param weight Peso en kg
     * @param height Altura en cm
     * @return BMI calculado
     */
    public Double calculateBmi(Double weight, Double height) {
        if (weight == null || height == null || height == 0) {
            throw new IllegalArgumentException("Peso y altura deben ser valores válidos");
        }
        
        // Convertir altura de cm a metros
        double heightInMeters = height / 100.0;
        
        // BMI = peso(kg) / altura(m)²
        double bmi = weight / (heightInMeters * heightInMeters);
        
        // Redondear a 2 decimales
        return Math.round(bmi * 100.0) / 100.0;
    }
    
    /**
     * Interpreta el valor de BMI según estándares de la OMS
     */
    public String interpretBmi(Double bmi) {
        if (bmi < 18.5) {
            return "Bajo peso";
        } else if (bmi < 25) {
            return "Peso normal";
        } else if (bmi < 30) {
            return "Sobrepeso";
        } else {
            return "Obesidad";
        }
    }
}
