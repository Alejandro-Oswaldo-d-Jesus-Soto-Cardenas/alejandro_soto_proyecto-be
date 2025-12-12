package pe.edu.vallegrande.vinumaw.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pe.edu.vallegrande.vinumaw.model.Purchase;
import pe.edu.vallegrande.vinumaw.service.impl.PurchaseServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
@Tag(name = "Purchases", description = "CRUD completo de compras con auditoría")
public class PurchaseRest {

    private final PurchaseServiceImpl service;

    // CREAR
    @PostMapping
    @Operation(summary = "Crear compra", description = "Crea cabecera + detalle en una transacción")
    public ResponseEntity<Purchase> create(@RequestBody Map<String, Object> request) {
        Integer suppliersId = (Integer) request.get("suppliersId");
        List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");
        Purchase purchase = service.create(suppliersId, items);
        return ResponseEntity.status(HttpStatus.CREATED).body(purchase);
    }

    // LISTAR ACTIVOS
    @GetMapping
    @Operation(summary = "Listar compras activas")
    public ResponseEntity<List<Purchase>> listActive() {
        return ResponseEntity.ok(service.listActive());
    }

    // VER DETALLE
    @GetMapping("/{id}")
    @Operation(summary = "Ver compra por ID")
    public ResponseEntity<Purchase> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // ELIMINAR LÓGICO
    @PatchMapping("/{id}")
    @Operation(summary = "Eliminar compra (lógico)", description = "Marca como eliminada con deleted_at")
    public ResponseEntity<Purchase> delete(@PathVariable Integer id) {
        return ResponseEntity.ok(service.delete(id));
    }

    // RESTAURAR
    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar compra", description = "Restaura con restored_at")
    public ResponseEntity<Purchase> restore(@PathVariable Integer id) {
        return ResponseEntity.ok(service.restore(id));
    }
}