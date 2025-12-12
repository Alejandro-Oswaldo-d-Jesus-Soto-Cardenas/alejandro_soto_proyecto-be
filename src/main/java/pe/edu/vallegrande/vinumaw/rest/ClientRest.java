package pe.edu.vallegrande.vinumaw.rest;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pe.edu.vallegrande.vinumaw.model.Client;
import pe.edu.vallegrande.vinumaw.service.ClientService;

@CrossOrigin(origins = "*")          // Permitir Conexión con Angular
@RestController
@RequestMapping("/v1/api/client")  // http://localhost:8088/v1/api/client
@Tag(name = "API de Cliente", description = "API for Client management")
public class ClientRest {

    // Inyección del service
    private final ClientService clientService;

    @Autowired
    public ClientRest(ClientService clientService) {
        this.clientService = clientService;
    }

    // Mapear Endpoint Listar Todos - tipo GET en POSTMAN
    @GetMapping
    @Operation(summary = "Obtener Todos los Clientes", description = "Get All Customers")
    public List <Client> findAll(){
        return clientService.findAll();
    }

    // Mapear Endpoint Listar por Estado - tipo GET en POSTMAN
    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener los Clientes por ESTADO", description = "Get Customer By STATUS")
    public List<Client> findByStatus(@PathVariable Boolean status) {
        return clientService.findByStatus(status);
    }

    // Mapear Endpoint Listar por ID - tipo GET en POSTMAN
    @GetMapping("/{id}")
    @Operation(summary = "Obtener los Clientes por ID", description = "Get Customer By ID")
    public Optional<Client> findById(@PathVariable Integer id) {
        return clientService.findById(id);
    }

    // Mapear Endpoint Registrar - tipo POST en POSTMAN
    @PostMapping("/save")
    @Operation(summary = "Guardar Cliente", description = "Save Customer")
    public Client save(@RequestBody Client client) {
        return clientService.save(client);
    }

    // Mapear Endpoint Actualizar - tipo PUT en POSTMAN
    @PutMapping("/update/{id}")
    @Operation(summary = "Actualizar Cliente", description = "Update Customer")
    public Client update(@PathVariable Integer id, @RequestBody Client client) {
        return clientService.update(client);
    }

    // Mapear Endpoint Eliminar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/delete/{id}")
    @Operation(summary = "Eliminado Lógico de Cliente", description = "Logical Delete Customer")
    public Client delete(@PathVariable Integer id) {
        return clientService.delete(id);
    }

    // Mapear Endpoint Restaurar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/restore/{id}")
    @Operation(summary = "Restaurado Lógico de Cliente", description = "Logical Restore Customer")
    public Client restore(@PathVariable Integer id) {
        return clientService.restore(id);
    }

}