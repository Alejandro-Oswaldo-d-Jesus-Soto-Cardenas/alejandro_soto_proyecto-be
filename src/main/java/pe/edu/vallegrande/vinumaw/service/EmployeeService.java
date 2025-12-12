package pe.edu.vallegrande.vinumaw.service;

import pe.edu.vallegrande.vinumaw.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {
    List<Employee> findAll();
    Optional<Employee> findById(Integer id);
    List<Employee> findByStatus(Boolean status);
    Employee save(Employee employee);
    Employee update(Employee employee);
    Employee delete(Integer id);
    Employee restore(Integer id);


}