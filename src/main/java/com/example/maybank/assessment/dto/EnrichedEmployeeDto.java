package com.example.maybank.assessment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnrichedEmployeeDto {

    private EmployeeResponse employee;
    private List<ThirdPartyPostDto> relatedPosts;
    private String enrichmentSource;
}
