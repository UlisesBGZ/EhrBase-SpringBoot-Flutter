package com.hospital.ehrbase.ehr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new EHR
 * 
 * @author Ulises BGZ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEhrRequest {

    private String subjectId;
    private String subjectNamespace;

    /**
     * Constructor with just subject ID
     */
    public CreateEhrRequest(String subjectId) {
        this.subjectId = subjectId;
        this.subjectNamespace = "hospital";
    }
}
