package com.hospital.ehrbase.ehr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for EHR (Electronic Health Record) information
 * 
 * @author Ulises BGZ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EhrDTO {

    private UUID ehrId;
    private String subjectId;
    private String subjectNamespace;
    private OffsetDateTime timeCreated;
    private String systemId;
    private String status;
    private String message;

    /**
     * Constructor for success response
     */
    public EhrDTO(UUID ehrId, String subjectId, OffsetDateTime timeCreated) {
        this.ehrId = ehrId;
        this.subjectId = subjectId;
        this.timeCreated = timeCreated;
        this.status = "success";
    }

    /**
     * Constructor for error response
     */
    public EhrDTO(String message) {
        this.status = "error";
        this.message = message;
    }
}
