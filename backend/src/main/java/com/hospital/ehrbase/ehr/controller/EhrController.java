package com.hospital.ehrbase.ehr.controller;

import com.hospital.ehrbase.ehr.dto.CompositionDTO;
import com.hospital.ehrbase.ehr.dto.CreateEhrRequest;
import com.hospital.ehrbase.ehr.dto.EhrDTO;
import com.hospital.ehrbase.ehr.service.EhrService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for EHR operations
 * 
 * Endpoints:
 * - POST /ehr/create: Create new EHR
 * - GET /ehr/{ehrId}: Get EHR by ID
 * - GET /ehr/subject/{subjectId}: Get EHR by subject ID
 * - POST /ehr/composition: Save composition
 * - GET /ehr/{ehrId}/composition/{compositionId}: Get composition
 * - GET /ehr/health: Health check
 * 
 * @author Ulises BGZ
 */
@RestController
@RequestMapping("/ehr")
@CrossOrigin(origins = "*")
public class EhrController {

    @Autowired
    private EhrService ehrService;

    /**
     * Create a new EHR
     * POST /ehr/create
     * 
     * @param request Create EHR request
     * @return EhrDTO with created EHR information
     */
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<?> createEhr(@Valid @RequestBody CreateEhrRequest request) {
        try {
            EhrDTO response = ehrService.createEhr(request);
            
            if ("error".equals(response.getStatus())) {
                return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
            }
            
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
                
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new EhrDTO("Failed to create EHR: " + e.getMessage()));
        }
    }

    /**
     * Get EHR by ID
     * GET /ehr/{ehrId}
     * 
     * @param ehrId EHR UUID
     * @return EhrDTO with EHR information
     */
    @GetMapping("/{ehrId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getEhrById(@PathVariable UUID ehrId) {
        try {
            EhrDTO response = ehrService.getEhrById(ehrId);
            
            if ("error".equals(response.getStatus())) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new EhrDTO("Failed to retrieve EHR: " + e.getMessage()));
        }
    }

    /**
     * Get EHR by subject ID
     * GET /ehr/subject/{subjectId}
     * 
     * @param subjectId Subject UUID
     * @param namespace Subject namespace (optional)
     * @return EhrDTO with EHR information
     */
    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getEhrBySubject(
            @PathVariable UUID subjectId,
            @RequestParam(required = false, defaultValue = "hospital") String namespace) {
        try {
            EhrDTO response = ehrService.getEhrBySubject(subjectId, namespace);
            
            if ("error".equals(response.getStatus())) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new EhrDTO("Failed to find EHR: " + e.getMessage()));
        }
    }

    /**
     * Save a composition
     * POST /ehr/composition
     * 
     * @param composition Composition data
     * @return CompositionDTO with results
     */
    @PostMapping("/composition")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<?> saveComposition(@Valid @RequestBody CompositionDTO composition) {
        try {
            CompositionDTO response = ehrService.saveComposition(composition);
            
            if ("error".equals(response.getStatus())) {
                return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
            }
            
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
                
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CompositionDTO("Failed to save composition: " + e.getMessage()));
        }
    }

    /**
     * Get composition by ID
     * GET /ehr/{ehrId}/composition/{compositionId}
     * 
     * @param ehrId EHR UUID
     * @param compositionId Composition UUID
     * @return CompositionDTO with composition data
     */
    @GetMapping("/{ehrId}/composition/{compositionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getComposition(
            @PathVariable UUID ehrId,
            @PathVariable UUID compositionId) {
        try {
            CompositionDTO response = ehrService.getComposition(ehrId, compositionId);
            
            if ("error".equals(response.getStatus())) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CompositionDTO("Failed to retrieve composition: " + e.getMessage()));
        }
    }

    /**
     * Health check
     * GET /ehr/health
     * 
     * @return Health status
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        try {
            return ResponseEntity.ok(ehrService.getHealthStatus());
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new EhrDTO("Service unavailable: " + e.getMessage()));
        }
    }
}
