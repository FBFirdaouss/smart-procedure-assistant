package com.company.smartprocedure.service;

import com.company.smartprocedure.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    private final DepartmentRepository departments;

    public DepartmentService(DepartmentRepository departments) {
        this.departments = departments;
    }

    public Set<String> listDepartmentNames() {
        return departments.findAll().stream()
                .map(d -> d.name())
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toCollection(java.util.TreeSet::new));
    }
}
