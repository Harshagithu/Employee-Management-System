package com.ems.service;

import com.ems.entity.Department;
import com.ems.entity.User;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getById(Long id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Department not found: " + id));
    }

    public Department create(String name, String description, Long managerId) {
        User manager = null;
        if (managerId != null) {
            manager = userRepository.findById(managerId).orElse(null);
        }
        Department dept = Department.builder()
            .name(name).description(description).manager(manager).build();
        return departmentRepository.save(dept);
    }

    public Department update(Long id, String name, String description, Long managerId) {
        Department dept = getById(id);
        dept.setName(name);
        dept.setDescription(description);
        if (managerId != null) {
            userRepository.findById(managerId).ifPresent(dept::setManager);
        }
        return departmentRepository.save(dept);
    }

    public void delete(Long id) {
        departmentRepository.deleteById(id);
    }
}