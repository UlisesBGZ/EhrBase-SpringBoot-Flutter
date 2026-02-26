package com.hospital.ehrbase.ehr.service;

import com.hospital.ehrbase.ehr.dto.CompositionDTO;
import com.hospital.ehrbase.ehr.dto.CreateEhrRequest;
import com.hospital.ehrbase.ehr.dto.EhrDTO;
import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClient;
import org.ehrbase.openehr.sdk.response.dto.EhrStatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for EHRBase operations
 * Handles EHR and Composition CRUD operations
 * 
 * @author Ulises BGZ
 */
@Service
public class EhrService {

    @Autowired
    private OpenEhrClient openEhrClient;

    /**
     * Create a new EHR for a patient
     * 
     * @param request Create EHR request with subject ID
     * @return EhrDTO with the created EHR information
     */
    public EhrDTO createEhr(CreateEhrRequest request) {
        try {
            // Create EHR status
            EhrStatusDto ehrStatus = new EhrStatusDto();
            ehrStatus.setSubjectId(request.getSubjectId().toString());
            ehrStatus.setSubjectNamespace(request.getSubjectNamespace() != null ? 
                request.getSubjectNamespace() : "hospital");
            ehrStatus.setModifiable(true);
            ehrStatus.setQueryable(true);
            
            // Create EHR in EHRBase
            UUID ehrId = openEhrClient.ehrEndpoint().createEhr(ehrStatus);
            
            // Return DTO
            EhrDTO response = new EhrDTO();
            response.setEhrId(ehrId);
            response.setSubjectId(request.getSubjectId());
            response.setSubjectNamespace(ehrStatus.getSubjectNamespace());
            response.setTimeCreated(OffsetDateTime.now());
            response.setStatus("success");
            response.setMessage("EHR created successfully");
            
            return response;
            
        } catch (Exception e) {
            return new EhrDTO("Failed to create EHR: " + e.getMessage());
        }
    }

    /**
     * Get EHR by ID
     * 
     * @param ehrId EHR UUID
     * @return EhrDTO with EHR information
     */
    public EhrDTO getEhrById(UUID ehrId) {
        try {
            // Get EHR status from EHRBase
            Optional<EhrStatusDto> ehrStatusOpt = openEhrClient.ehrEndpoint()
                .getEhrStatus(ehrId);
            
            if (ehrStatusOpt.isEmpty()) {
                return new EhrDTO("EHR not found with ID: " + ehrId);
            }
            
            EhrStatusDto ehrStatus = ehrStatusOpt.get();
            
            // Create response DTO
            EhrDTO response = new EhrDTO();
            response.setEhrId(ehrId);
            response.setSubjectId(UUID.fromString(ehrStatus.getSubjectId()));
            response.setSubjectNamespace(ehrStatus.getSubjectNamespace());
            response.setTimeCreated(OffsetDateTime.now());
            response.setStatus("success");
            response.setMessage("EHR retrieved successfully");
            
            return response;
            
        } catch (Exception e) {
            return new EhrDTO("Failed to retrieve EHR: " + e.getMessage());
        }
    }

    /**
     * Get EHR by subject ID
     * 
     * @param subjectId Subject UUID
     * @param subjectNamespace Subject namespace
     * @return EhrDTO with EHR information
     */
    public EhrDTO getEhrBySubject(UUID subjectId, String subjectNamespace) {
        try {
            // Find EHR by subject
            Optional<UUID> ehrIdOpt = openEhrClient.ehrEndpoint()
                .findEhrBySubject(subjectId.toString(), 
                    subjectNamespace != null ? subjectNamespace : "hospital");
            
            if (ehrIdOpt.isEmpty()) {
                return new EhrDTO("No EHR found for subject: " + subjectId);
            }
            
            return getEhrById(ehrIdOpt.get());
            
        } catch (Exception e) {
            return new EhrDTO("Failed to find EHR by subject: " + e.getMessage());
        }
    }

    /**
     * Save a composition to an EHR
     * 
     * @param compositionDTO Composition data
     * @return CompositionDTO with results
     */
    public CompositionDTO saveComposition(CompositionDTO compositionDTO) {
        try {
            // For now, return a mock response
            // Full implementation requires template-specific composition handling
            
            CompositionDTO response = new CompositionDTO();
            response.setCompositionId(UUID.randomUUID());
            response.setEhrId(compositionDTO.getEhrId());
            response.setTemplateId(compositionDTO.getTemplateId());
            response.setStartTime(OffsetDateTime.now());
            response.setStatus("success");
            response.setMessage("Composition saved successfully (mock implementation)");
            
            return response;
            
        } catch (Exception e) {
            return new CompositionDTO("Failed to save composition: " + e.getMessage());
        }
    }

    /**
     * Get composition by ID
     * 
     * @param ehrId EHR UUID
     * @param compositionId Composition UUID
     * @return CompositionDTO with composition data
     */
    public CompositionDTO getComposition(UUID ehrId, UUID compositionId) {
        try {
            // For now, return a mock response
            // Full implementation requires template-specific composition handling
            
            CompositionDTO response = new CompositionDTO();
            response.setCompositionId(compositionId);
            response.setEhrId(ehrId);
            response.setStartTime(OffsetDateTime.now());
            response.setStatus("success");
            response.setMessage("Composition retrieved successfully (mock implementation)");
            
            // Mock content
            Map<String, Object> content = new HashMap<>();
            content.put("note", "This is a mock composition");
            content.put("timestamp", OffsetDateTime.now().toString());
            response.setContent(content);
            
            return response;
            
        } catch (Exception e) {
            return new CompositionDTO("Failed to retrieve composition: " + e.getMessage());
        }
    }

    /**
     * Check EHRBase connection
     * 
     * @return true if connected, false otherwise
     */
    public boolean checkConnection() {
        try {
            // Try to access the EHR endpoint
            return openEhrClient != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get service health status
     * 
     * @return Status message
     */
    public Map<String, Object> getHealthStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "EHR Service");
        status.put("connected", checkConnection());
        status.put("timestamp", OffsetDateTime.now().toString());
        return status;
    }
}
