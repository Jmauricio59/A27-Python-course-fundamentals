package com.axity.renta.service;

import com.axity.renta.dto.CategoryResponse;
import com.axity.renta.repository.VehicleCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final VehicleCategoryRepository repository;

    public CategoryService(VehicleCategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream().map(CategoryResponse::from).toList();
    }
}
