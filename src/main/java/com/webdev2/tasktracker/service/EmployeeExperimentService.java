package com.webdev2.tasktracker.service;

import com.webdev2.tasktracker.model.Department;
import com.webdev2.tasktracker.model.Employee;
import com.webdev2.tasktracker.model.Student;
import com.webdev2.tasktracker.repository.DepartmentRepository;
import com.webdev2.tasktracker.repository.EmployeeRepository;
import com.webdev2.tasktracker.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class EmployeeExperimentService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public EmployeeExperimentService(EmployeeRepository employeeRepository,
                                     DepartmentRepository departmentRepository,
                                     StudentRepository studentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    // Variant A: Non-transactional read -> triggers LazyInitializationException
    public Employee getEmployeeOutsideTx(Long id) {
        return employeeRepository.findById(id).orElseThrow();
    }

    // Variant B: Fix 1 -> @Transactional keeps persistence context open
    @Transactional
    public String getDepartmentNameTransactional(Long id) {
        Employee e = employeeRepository.findById(id).orElseThrow();
        return e.getDepartment().getName();
    }

    // Variant C: Fix 2 -> JOIN FETCH loads Employee + Department in 1 query
    public String getDepartmentNameJoinFetch(Long id) {
        Employee e = employeeRepository.findByIdWithDepartment(id).orElseThrow();
        return e.getDepartment().getName();
    }

    // Task 4A: Remove employee from collection -> orphanRemoval deletes row
    @Transactional
    public void removeFirstEmployeeFromDept(Long deptId) {
        Department d = departmentRepository.findById(deptId).orElseThrow();
        if (!d.getEmployees().isEmpty()) {
            Employee toRemove = d.getEmployees().get(0);
            d.removeEmployee(toRemove);
            departmentRepository.save(d);
        }
    }

    // Task 4B: Delete student -> enrollments removed, shared Course survives
    @Transactional
    public void deleteStudent(Long studentId) {
        studentRepository.deleteById(studentId);
    }
}