package com.hospital.ehrbase.composition.controller;

import com.hospital.ehrbase.composition.dto.BmiRequest;
import com.hospital.ehrbase.composition.dto.BmiResponse;
import com.hospital.ehrbase.composition.service.BmiCompositionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controlador REST para operaciones de BMI
 * Endpoints para crear y consultar composiciones de BMI
 */
@RestController
@RequestMapping("/composition/bmi")
@CrossOrigin(origins = "*")
public class BmiController {

    @Autowired
    private BmiCompositionService bmiService;

    /**
     * Endpoint para guardar una nueva composición BMI
     * POST /api/composition/bmi
     * 
     * @param request Datos de BMI (ehrId, weight, height)
     * @return Respuesta con el BMI calculado y el UUID de la composición
     */
    @PostMapping
    public ResponseEntity<BmiResponse> createBmiComposition(@Valid @RequestBody BmiRequest request) {
        try {
            // Calcular BMI
            Double bmi = bmiService.calculateBmi(request.getWeight(), request.getHeight());
            String interpretation = bmiService.interpretBmi(bmi);
            
            // Guardar composición en EHRBase
            UUID compositionId = bmiService.saveBmiComposition(
                request.getEhrId(), 
                request.getWeight(), 
                request.getHeight()
            );
            
            // Construir respuesta
            BmiResponse response = BmiResponse.success(
                compositionId, 
                request.getEhrId(), 
                request.getWeight(), 
                request.getHeight(), 
                bmi, 
                interpretation
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BmiResponse("Error al crear composición BMI: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para calcular BMI sin guardar
     * POST /api/composition/bmi/calculate
     * 
     * @param weight Peso en kg
     * @param height Altura en cm  
     * @return BMI calculado e interpretación
     */
    @PostMapping("/calculate")
    public ResponseEntity<BmiResponse> calculateBmi(
            @RequestParam Double weight, 
            @RequestParam Double height) {
        try {
            Double bmi = bmiService.calculateBmi(weight, height);
            String interpretation = bmiService.interpretBmi(bmi);
            
            BmiResponse response = new BmiResponse();
            response.setWeight(weight);
            response.setHeight(height);
            response.setBmi(bmi);
            response.setInterpretation(interpretation);
            response.setStatus("success");
            response.setMessage("BMI calculated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BmiResponse("Error al calcular BMI: " + e.getMessage()));
        }
    }
}
