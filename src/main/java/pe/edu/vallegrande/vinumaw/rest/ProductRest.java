package pe.edu.vallegrande.vinumaw.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vinumaw.model.Product;
import pe.edu.vallegrande.vinumaw.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/v1/api/products")
@Tag(name = "Productos", description = "API para gestión de productos")
public class ProductRest {

    @Autowired
    private ProductService service;

    @Operation(summary = "Obtener todos los productos", description = "Devuelve una lista de todos los productos activos")
    @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente")
    @GetMapping
    public ResponseEntity<List<Product>> getAll() {
        return new ResponseEntity<>(service.getAll(), HttpStatus.OK);
    }

    @Operation(summary = "Obtener producto por ID", description = "Devuelve un producto específico según su ID")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Integer id) {
        Product product = service.getById(id);
        return product != null ? new ResponseEntity<>(product, HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @Operation(summary = "Crear un nuevo producto", description = "Crea un nuevo producto en la base de datos")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        return new ResponseEntity<>(service.create(product), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar un producto", description = "Actualiza los datos de un producto existente")
    @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Integer id, @RequestBody Product product) {
        Product updatedProduct = service.update(id, product);
        return updatedProduct != null ? new ResponseEntity<>(updatedProduct, HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @Operation(summary = "Eliminar un producto lógicamente", description = "Marca un producto como inactivo en lugar de eliminarlo físicamente")
    @ApiResponse(responseCode = "204", description = "Producto marcado como inactivo exitosamente")
    @PatchMapping("/{id}/delete")
    public ResponseEntity<Void> logicalDelete(@PathVariable Integer id) {
        service.logicalDelete(id); // Asegúrate de que ProductService tenga este método
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "Restaurar un producto", description = "Restaura un producto previamente marcado como inactivo")
    @ApiResponse(responseCode = "204", description = "Producto restaurado exitosamente")
    @PatchMapping("/{id}/restore")
    public ResponseEntity<Void> restore(@PathVariable Integer id) {
        service.restore(id); // Asegúrate de que ProductService tenga este método
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "Obtener productos por estado", description = "Devuelve una lista de productos filtrados por estado (activo/inactivo)")
    @ApiResponse(responseCode = "200", description = "Lista de productos filtrada por estado")
    @GetMapping("/by-state")
    public ResponseEntity<List<Product>> getByState(@RequestParam boolean active) {
        return new ResponseEntity<>(service.getByState(active), HttpStatus.OK);
    }
}