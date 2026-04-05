package com.example.maybank.assessment.repository;

import com.example.maybank.assessment.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Employee> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT e FROM Employee e WHERE " +
            "(:department IS NULL OR e.department = :department) AND " +
            "(:isActive IS NULL OR e.isActive = :isActive)")
    Page<Employee> findByFilters(
            @Param("department") String department,
            @Param("isActive") Boolean isActive,
            Pageable pageable);
}
