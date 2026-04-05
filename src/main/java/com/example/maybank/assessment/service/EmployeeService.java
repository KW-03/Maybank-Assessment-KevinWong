package com.example.maybank.assessment.service;

import com.example.maybank.assessment.dto.EmployeeRequest;
import com.example.maybank.assessment.dto.EmployeeResponse;
import com.example.maybank.assessment.dto.EnrichedEmployeeDto;
import com.example.maybank.assessment.dto.PagedResponse;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployeeById(Long id);

    PagedResponse<EmployeeResponse> getAllEmployees(int page, int size, String department, Boolean isActive);

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    void deleteEmployee(Long id);

    EnrichedEmployeeDto getEnrichedEmployee(Long id);
}
