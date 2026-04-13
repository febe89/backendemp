package com.example.springsec;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private LocalDate joiningDate;
    private LocalDate relieveDate;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    private Double salary;

    private String createdBy; // logged-in user email
    private String fileName;
}