package com.excelr;

import jakarta.persistence.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"manager","email"}))
class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    String manager;
    public String name, email, department, roleTitle, status;
}

interface Employees extends JpaRepository<Employee,Long> {
    List<Employee> findByManagerOrderByIdDesc(String manager);
    Optional<Employee> findByIdAndManager(Long id, String manager);
}
