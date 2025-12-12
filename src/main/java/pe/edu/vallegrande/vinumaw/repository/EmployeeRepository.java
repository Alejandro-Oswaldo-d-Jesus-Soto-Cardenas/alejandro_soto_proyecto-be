package pe.edu.vallegrande.vinumaw.repository;

import pe.edu.vallegrande.vinumaw.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findByStatus(Boolean status);
}