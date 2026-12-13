package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Department;

import java.util.List;

public interface DepartmentRepository {

    List<Department> findAll();
}
