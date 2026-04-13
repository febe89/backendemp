package com.example.springsec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository repo;

    public Employee save(Employee emp) {
        return repo.save(emp);
    }

    public List<Employee> getAll() {
        return repo.findAll();
    }

    public List<Employee> getByUser(String email) {
        return repo.findByCreatedBy(email);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
