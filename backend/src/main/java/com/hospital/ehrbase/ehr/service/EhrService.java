package com.hospital.ehrbase.ehr.service;

import com.hospital.ehrbase.ehr.dto.CompositionDTO;
import com.hospital.ehrbase.ehr.dto.CreateEhrRequest;
import com.hospital.ehrbase.ehr.dto.EhrDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for EHRBase operations
 * Handles EHR and Composition CRUD operations
 * 
 * @author Ulises BGZ
 */
@Service
public class EhrService {

    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    @Qualifier("ehrbaseJdbcTemplate")
    private JdbcTemplate jdbcTemplate;
    
    @Value("${ehrbase.url}")
    private String ehrbaseUrl;

    /**
     * Create a new EHR for a patient
     * Uses direct REST API call to EHRBase instead of SDK for better control
     * 
     * @param request Create EHR request with subject ID
     * @return EhrDTO with the created EHR information
     */
    public EhrDTO createEhr(CreateEhrRequest request) {
        try {
            // Build EHR_STATUS JSON according to openEHR spec
            Map<String, Object> ehrStatus = new HashMap<>();
            ehrStatus.put("_type", "EHR_STATUS");
            ehrStatus.put("archetype_node_id", "openEHR-EHR-EHR_STATUS.generic.v1");
            
            Map<String, String> name = new HashMap<>();
            name.put("value", "EHR Status");
            ehrStatus.put("name", name);
            
            // Subject configuration with external_ref
            Map<String, Object> subject = new HashMap<>();
            Map<String, Object> externalRef = new HashMap<>();
            
            // ID as GenericId with scheme
            Map<String, String> id = new HashMap<>();
            id.put("_type", "GENERIC_ID");
            id.put("value", request.getSubjectId());
            id.put("scheme", "id_scheme");
            
            externalRef.put("id", id);
            externalRef.put("namespace", request.getSubjectNamespace() != null ? 
                request.getSubjectNamespace() : "hospital");
            externalRef.put("type", "PERSON");
            
            subject.put("external_ref", externalRef);
            ehrStatus.put("subject", subject);
            
            ehrStatus.put("is_queryable", true);
            ehrStatus.put("is_modifiable", true);
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Prefer", "return=representation");
            
            // Create request entity
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(ehrStatus, headers);
            
            // Make POST request to EHRBase
            String url = ehrbaseUrl + "/rest/openehr/v1/ehr";
            ResponseEntity<Map> response = restTemplate.exchange(
                url, 
                HttpMethod.POST, 
                entity, 
                Map.class
            );
            
            // Extract EHR ID from response
            Map<String, Object> responseBody = response.getBody();
            Map<String, String> ehrId = (Map<String, String>) responseBody.get("ehr_id");
            UUID ehrUuid = UUID.fromString(ehrId.get("value"));
            
            // Build response DTO
            EhrDTO result = new EhrDTO();
            result.setEhrId(ehrUuid);
            result.setSubjectId(request.getSubjectId());
            result.setSubjectNamespace(request.getSubjectNamespace() != null ? 
                request.getSubjectNamespace() : "hospital");
            result.setTimeCreated(OffsetDateTime.now());
            result.setStatus("success");
            result.setMessage("EHR created successfully");
            
            return result;
            
        } catch (Exception e) {
            e.printStackTrace();
            return new EhrDTO("Failed to create EHR: " + e.getMessage());
        }
    }

    /**
     * Get all EHRs using EHRBase REST API
     * Uses AQL (Archetype Query Language) to query all EHRs
     * 
     * @return List of EhrDTO with all EHRs
     */
    public List<EhrDTO> getAllEhrs() {
        System.out.println("=== getAllEhrs() called ===");
        try {
            // AQL query to get all EHRs with their subject information
            // Note: ORDER BY not supported for EHR time_created in EHRBase
            String aqlQuery = "SELECT e/ehr_id/value, e/time_created/value, " +
                            "e/ehr_status/subject/external_ref/id/value, " +
                            "e/ehr_status/subject/external_ref/namespace " +
                            "FROM EHR e";
            
            System.out.println("AQL Query: " + aqlQuery);
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("q", aqlQuery);
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // Make POST request to EHRBase AQL endpoint
            String url = ehrbaseUrl + "/rest/openehr/v1/query/aql";
            System.out.println("Calling EHRBase AQL endpoint: " + url);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            System.out.println("Response status: " + response.getStatusCode());
            
            // Parse response
            Map<String, Object> responseBody = response.getBody();
            
            // EHRBase returns rows in format: {rows={rows=[val1, val2, val3, val4, val5, ...]}}
            // The data is a flat list where every 4 elements represent one EHR
            Object rowsContainer = responseBody.get("rows");
            if (rowsContainer == null || !(rowsContainer instanceof Map)) {
                System.out.println("No rows container found in response");
                return new ArrayList<>();
            }
            
            Map<String, Object> rowsMap = (Map<String, Object>) rowsContainer;
            Object rowsData = rowsMap.get("rows");
            
            if (rowsData == null || !(rowsData instanceof List)) {
                System.out.println("No rows data found");
                return new ArrayList<>();
            }
            
            List<Object> flatRows = (List<Object>) rowsData;
            System.out.println("Total values in flat rows: " + flatRows.size());
            
            if (flatRows.isEmpty()) {
                System.out.println("No EHRs found in EHRBase");
                return new ArrayList<>();
            }
            
            // Convert flat rows to EhrDTO objects
            // Each EHR has 4 values: ehrId, timeCreated, subjectId, subjectNamespace
            List<EhrDTO> ehrs = new ArrayList<>();
            for (int i = 0; i < flatRows.size(); i += 4) {
                try {
                    if (i + 3 < flatRows.size()) {
                        String ehrIdStr = flatRows.get(i).toString();
                        String timeCreatedStr = flatRows.get(i + 1).toString();
                        String subjectId = flatRows.get(i + 2) != null ? 
                            flatRows.get(i + 2).toString() : "unknown";
                        String subjectNamespace = flatRows.get(i + 3) != null ? 
                            flatRows.get(i + 3).toString() : "hospital";
                        
                        System.out.println("Processing EHR: " + ehrIdStr + ", Subject: " + subjectId);
                        
                        EhrDTO dto = new EhrDTO();
                        dto.setEhrId(UUID.fromString(ehrIdStr));
                        dto.setSubjectId(subjectId);
                        dto.setSubjectNamespace(subjectNamespace);
                        dto.setTimeCreated(OffsetDateTime.parse(timeCreatedStr));
                        dto.setStatus("success");
                        
                        ehrs.add(dto);
                    }
                } catch (Exception rowError) {
                    System.err.println("Error processing row at index " + i + ": " + rowError.getMessage());
                    rowError.printStackTrace();
                }
            }
            
            System.out.println("Returning " + ehrs.size() + " EHRs");
            return ehrs;
            
        } catch (Exception e) {
            System.err.println("ERROR in getAllEhrs(): " + e.getMessage());
            e.printStackTrace();
            // Return empty list on error instead of throwing exception
            return new ArrayList<>();
        }
    }
    
    /**
     * Extract subject ID from party JSON
     * Party JSON structure: {"external_ref":{"id":{"value":"SUBJECT-ID",...},...}}
     */
    private String extractSubjectIdFromParty(String partyJson) {
        if (partyJson == null || partyJson.isEmpty()) {
            return "unknown";
        }
        try {
            // Simple JSON parsing without external library
            int valueIndex = partyJson.indexOf("\"value\":");
            if (valueIndex == -1) return "unknown";
            
            int startQuote = partyJson.indexOf("\"", valueIndex + 9);
            int endQuote = partyJson.indexOf("\"", startQuote + 1);
            
            if (startQuote != -1 && endQuote != -1) {
                return partyJson.substring(startQuote + 1, endQuote);
            }
            return "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }
    
    /**
     * Extract subject namespace from party JSON
     */
    private String extractSubjectNamespaceFromParty(String partyJson) {
        if (partyJson == null || partyJson.isEmpty()) {
            return "hospital";
        }
        try {
            int namespaceIndex = partyJson.indexOf("\"namespace\":");
            if (namespaceIndex == -1) return "hospital";
            
            int startQuote = partyJson.indexOf("\"", namespaceIndex + 13);
            int endQuote = partyJson.indexOf("\"", startQuote + 1);
            
            if (startQuote != -1 && endQuote != -1) {
                return partyJson.substring(startQuote + 1, endQuote);
            }
            return "hospital";
        } catch (Exception e) {
            return "hospital";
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
            // TODO: Llamar a openEhrClient.ehrEndpoint() cuando API esté clara
            // Por ahora retornamos información básica
            
            EhrDTO response = new EhrDTO();
            response.setEhrId(ehrId);
            response.setTimeCreated(OffsetDateTime.now());
            response.setStatus("success");
            response.setMessage("EHR exists (basic check)");
            
            return response;
            
        } catch (Exception e) {
            return new EhrDTO("Failed to retrieve EHR: " + e.getMessage());
        }
    }

    /**
     * Delete an EHR (for testing/development only)
     * 
     * WARNING: In production, EHRs should NEVER be deleted (medical records are permanent)
     * This is ONLY for development/testing purposes
     * 
     * @param ehrId EHR UUID to delete
     * @return true if deleted, false if not found
     */
    public boolean deleteEhr(UUID ehrId) {
        try {
            System.out.println("=== deleteEhr() called for ID: " + ehrId + " ===");
            
            String ehrIdStr = ehrId.toString();
            
            // First check if EHR exists
            String checkSql = "SELECT COUNT(*) FROM ehr.ehr WHERE id = ?::uuid";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, ehrIdStr);
            
            if (count == null || count == 0) {
                System.out.println("EHR not found: " + ehrId);
                return false;
            }
            
            System.out.println("EHR found! Deleting related records...");
            
            // Delete child *_version tables (CASCADE will delete *_data tables automatically)
            // Order doesn't matter since they all have ON DELETE CASCADE
            
            // 1. Delete composition versions (CASCADE deletes comp_data)
            String deleteCompVersionSql = "DELETE FROM ehr.comp_version WHERE ehr_id = ?::uuid";
            int compDeleted = jdbcTemplate.update(deleteCompVersionSql, ehrIdStr);
            System.out.println("comp_version deleted: " + compDeleted + " (comp_data deleted automatically)");
            
            // 2. Delete folder versions (CASCADE deletes ehr_folder_data)
            String deleteFolderVersionSql = "DELETE FROM ehr.ehr_folder_version WHERE ehr_id = ?::uuid";
            int folderDeleted = jdbcTemplate.update(deleteFolderVersionSql, ehrIdStr);
            System.out.println("ehr_folder_version deleted: " + folderDeleted + " (ehr_folder_data deleted automatically)");
            
            // 3. Delete status versions (CASCADE deletes ehr_status_data)
            String deleteStatusVersionSql = "DELETE FROM ehr.ehr_status_version WHERE ehr_id = ?::uuid";
            int statusDeleted = jdbcTemplate.update(deleteStatusVersionSql, ehrIdStr);
            System.out.println("ehr_status_version deleted: " + statusDeleted + " (ehr_status_data deleted automatically)");
            
            // 4. Finally delete the EHR
            String deleteEhrSql = "DELETE FROM ehr.ehr WHERE id = ?::uuid";
            int ehrDeleted = jdbcTemplate.update(deleteEhrSql, ehrIdStr);
            System.out.println("ehr deleted: " + ehrDeleted);
            
            if (ehrDeleted > 0) {
                System.out.println("=== DELETE COMPLETED SUCCESSFULLY ===");
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("ERROR in deleteEhr(): " + e.getMessage());
            e.printStackTrace();
            return false;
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
            // TODO: Implementar búsqueda cuando API del SDK esté clara
            // Por ahora retornamos mensaje indicando que no está implementado
            return new EhrDTO("EHR lookup by subject not yet implemented");
            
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
            // Try to ping EHRBase REST API
            String url = ehrbaseUrl + "/rest/openehr/v1/definition/template/adl1.4";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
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
