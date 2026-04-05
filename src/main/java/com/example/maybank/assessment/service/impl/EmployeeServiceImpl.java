package com.example.maybank.assessment.service.impl;

import com.example.maybank.assessment.dto.*;
import com.example.maybank.assessment.entity.Employee;
import com.example.maybank.assessment.exception.DuplicateResourceException;
import com.example.maybank.assessment.exception.ResourceNotFoundException;
import com.example.maybank.assessment.repository.EmployeeRepository;
import com.example.maybank.assessment.service.EmployeeService;
import com.example.maybank.assessment.service.ThirdPartyService;
import com.example.maybank.assessment.util.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ThirdPartyService thirdPartyService;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating employee with email: {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee with email '" + request.getEmail() + "' already exists");
        }

        Employee employee = employeeMapper.toEntity(request);
        Employee saved = employeeRepository.save(employee);

        log.info("Employee created successfully with ID: {}", saved.getId());
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        log.info("Fetching employee with ID: {}", id);
        Employee employee = findEmployeeById(id);
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeResponse> getAllEmployees(int page, int size, String department, Boolean isActive) {
        log.info("Fetching employees - page: {}, size: {}, department: {}, isActive: {}", page, size, department, isActive);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Employee> employeePage = employeeRepository.findByFilters(department, isActive, pageable);

        List<EmployeeResponse> content = employeePage.getContent()
                .stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());

        return PagedResponse.<EmployeeResponse>builder()
                .content(content)
                .currentPage(employeePage.getNumber())
                .totalPages(employeePage.getTotalPages())
                .totalElements(employeePage.getTotalElements())
                .pageSize(employeePage.getSize())
                .isFirst(employeePage.isFirst())
                .isLast(employeePage.isLast())
                .hasNext(employeePage.hasNext())
                .hasPrevious(employeePage.hasPrevious())
                .build();
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        log.info("Updating employee with ID: {}", id);

        Employee employee = findEmployeeById(id);

        // Check email uniqueness if email is being changed
        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already in use");
        }

        employeeMapper.updateEntityFromRequest(employee, request);
        Employee updated = employeeRepository.save(employee);

        log.info("Employee updated successfully with ID: {}", updated.getId());
        return employeeMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        log.info("Deleting (soft) employee with ID: {}", id);
        Employee employee = findEmployeeById(id);
        employee.setIsActive(false);
        employeeRepository.save(employee);
        log.info("Employee soft-deleted with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public EnrichedEmployeeDto getEnrichedEmployee(Long id) {
        log.info("Fetching enriched employee with ID: {}", id);

        Employee employee = findEmployeeById(id);
        EmployeeResponse employeeResponse = employeeMapper.toResponse(employee);

        // Nested 3rd-party API call
        List<ThirdPartyPostDto> posts = thirdPartyService.getPostsByUserId(1);

        return EnrichedEmployeeDto.builder()
                .employee(employeeResponse)
                .relatedPosts(posts)
                .enrichmentSource("https://jsonplaceholder.typicode.com/posts")
                .build();
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }
}
