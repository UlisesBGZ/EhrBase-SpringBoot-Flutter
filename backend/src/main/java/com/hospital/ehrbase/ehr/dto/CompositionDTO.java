package com.hospital.ehrbase.ehr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for Composition information
 * 
 * @author Ulises BGZ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompositionDTO {

    private UUID compositionId;
    private UUID ehrId;
    private String templateId;
    private OffsetDateTime startTime;
    private String compositionName;
    private String language;
    private String territory;
    private Map<String, Object> content;
    private String status;
    private String message;

    /**
     * Constructor for success response
     */
    public CompositionDTO(UUID compositionId, UUID ehrId, String templateId) {
        this.compositionId = compositionId;
        this.ehrId = ehrId;
        this.templateId = templateId;
        this.status = "success";
    }

    /**
     * Constructor for error response
     */
    public CompositionDTO(String message) {
        this.status = "error";
        this.message = message;
    }
}
