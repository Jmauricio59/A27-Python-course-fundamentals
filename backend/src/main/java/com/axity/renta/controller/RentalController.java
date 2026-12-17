package com.axity.renta.controller;

import com.axity.renta.dto.RentalRequest;
import com.axity.renta.dto.RentalResponse;
import com.axity.renta.dto.ReturnRequest;
import com.axity.renta.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService service;

    public RentalController(RentalService service) {
        this.service = service;
    }

    @GetMapping
    public List<RentalResponse> list() {
        return service.findAll();
    }

    @GetMapping("/active")
    public List<RentalResponse> active() {
        return service.findActive();
    }

    @GetMapping("/{id}")
    public RentalResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse create(@Valid @RequestBody RentalRequest request, Authentication authentication) {
        return service.create(request, authentication.getName());
    }

    @PutMapping("/{id}/return")
    public RentalResponse registerReturn(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return service.registerReturn(id, request);
    }
}
