package pe.edu.vallegrande.vinumaw.service.impl;

import pe.edu.vallegrande.vinumaw.model.Client;
import pe.edu.vallegrande.vinumaw.model.Employee;
import pe.edu.vallegrande.vinumaw.repository.EmployeeRepository;
import pe.edu.vallegrande.vinumaw.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    public List<Employee> findByStatus(Boolean status) {
        return employeeRepository.findByStatus(status);
    }

    @Override
    public Optional<Employee> findById(Integer id) {
        return employeeRepository.findById(id);
    }

    @Override
    public Employee save(Employee employee) {
        employee.setStatus(true); // Activo
        employee.setEmployedAt(LocalDateTime.now());
        return employeeRepository.save(employee);
    }

    @Override
    public Employee update(Employee employee) {
        employee.setStatus(true);
        return employeeRepository.save(employee);
    }

    @Override
    public Employee delete(Integer id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        employee.setStatus(false); // 0 = Inactivo
        return employeeRepository.save(employee);
    }

    @Override
    public Employee restore(Integer id) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(id);
        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();
            employee.setStatus(true);  // 1 = activo
            employeeRepository.save(employee);
        }
        return null;
    }
}