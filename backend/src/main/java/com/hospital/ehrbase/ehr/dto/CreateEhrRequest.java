package com.hospital.ehrbase.ehr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for creating a new EHR
 * 
 * @author Ulises BGZ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEhrRequest {

    private UUID subjectId;
    private String subjectNamespace;

    /**
     * Constructor with just subject ID
     */
    public CreateEhrRequest(UUID subjectId) {
        this.subjectId = subjectId;
        this.subjectNamespace = "hospital";
    }
}
