# Project Structure

```
src/main/java/com/example/maybank/assessment
├── DemoApplication.java
├── config/
│   ├── AppConfig.java
│   └── LoggingAspect.java
├── controller/
│   └── EmployeeController.java
├── dto/
│   ├── ApiResponse.java
│   ├── EmployeeRequest.java
│   ├── EmployeeResponse.java
│   ├── PagedResponse.java
│   ├── ThirdPartyPostDto.java
│   └── EnrichedEmployeeDto.java
├── entity/
│   └── Employee.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   └── EmployeeRepository.java
├── service/
│   ├── EmployeeService.java
│   ├── ThirdPartyService.java
│   └── impl/
│       └── EmployeeServiceImpl.java
└── util/
    └── EmployeeMapper.java
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| SQL Server | 2019+ (local) |
