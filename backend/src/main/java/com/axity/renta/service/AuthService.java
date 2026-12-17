package com.axity.renta.service;

import com.axity.renta.dto.LoginRequest;
import com.axity.renta.dto.LoginResponse;
import com.axity.renta.entity.Employee;
import com.axity.renta.exception.InvalidCredentialsException;
import com.axity.renta.repository.EmployeeRepository;
import com.axity.renta.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByUsername(request.username())
                .filter(e -> passwordEncoder.matches(request.password(), e.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return new LoginResponse(jwtService.generateToken(employee.getUsername()), "Bearer",
                jwtService.getExpirationMs(), employee.getFullName());
    }
}
