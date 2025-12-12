package pe.edu.vallegrande.vinumaw.rest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException; // Asegúrate de que esta sea la importación correcta
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import pe.edu.vallegrande.vinumaw.model.Employee;
import pe.edu.vallegrande.vinumaw.service.EmployeeService;

@CrossOrigin(origins = "*")          // Permitir Conexión con Angular
@RestController
@RequestMapping("/v1/api/employee")  // http://localhost:8088/v1/api/employee
@Tag(name = "API de Empleado", description = "API for Employee management")
public class EmployeeRest {

    // Inyección del service
    private final EmployeeService employeeService;

    @Autowired
    public EmployeeRest(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    // Mapear Endpoint Listar Todos - tipo GET en POSTMAN
    @GetMapping
    @Operation(summary = "Mostrar Todos los Empleados", description = "Get All Employees")
    public List <Employee> findAll(){
        return employeeService.findAll();
    }

    // Mapear Endpoint Listar por Estado - tipo GET en POSTMAN
    @GetMapping("/status/{status}")
    @Operation(summary = "Mostrar los Empleados por ESTADO", description = "Get Employee By STATUS")
    public List<Employee> findByStatus(@PathVariable Boolean status) {
        return employeeService.findByStatus(status);
    }

    // Mapear Endpoint Listar por ID - tipo GET en POSTMAN
    @GetMapping("/{id}")
    @Operation(summary = "Mostrar los Empleados por ID", description = "Get Employee By ID")
    public Optional<Employee> findById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }

    // Mapear Endpoint Registrar - tipo POST en POSTMAN
    @PostMapping("/save")
    @Operation(summary = "Registrar Empleado", description = "Save Employee")
    public Employee save(@RequestBody Employee employee) {
        return employeeService.save(employee);
    }

    // Mapear Endpoint Actualizar - tipo PUT en POSTMAN
    @PutMapping("/update/{id}")
    @Operation(summary = "Actualizar Empleado", description = "Update Employee")
    public Employee update(@PathVariable Integer id, @RequestBody Employee employee) {
        return employeeService.update(employee);}

    // Mapear Endpoint Eliminar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/delete/{id}")
    @Operation(summary = "Eliminado Lógico de Empleado", description = "Logical Delete Employee")
    public Employee delete(@PathVariable Integer id) {
        return employeeService.delete(id);
    }

    // Mapear Endpoint Restaurar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/restore/{id}")
    @Operation(summary = "Restaurado Lógico de Empleado", description = "Logical Restore Employee")
    public Employee restore(@PathVariable Integer id) {
        return employeeService.restore(id);
    }}