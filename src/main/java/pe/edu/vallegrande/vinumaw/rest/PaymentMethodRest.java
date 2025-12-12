package pe.edu.vallegrande.vinumaw.rest;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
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
import pe.edu.vallegrande.vinumaw.model.PaymentMethod;
import pe.edu.vallegrande.vinumaw.service.PaymentMethodService;

@RestController
@RequestMapping("/v1/api/payment")
@CrossOrigin(origins = "*")
@Tag(name = "API de Método de Pago", description = "API for Payment Method management")
public class PaymentMethodRest {

    // Debe ser del tipo del servicio, no del controlador
    private final PaymentMethodService paymentMethodService;

    @Autowired
    public PaymentMethodRest(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }

    @GetMapping
    @Operation(summary = "Obtener Todos los Métodos de Pago", description = "Get All Payment Methods")
    public List<PaymentMethod> findAll() {
        return paymentMethodService.findAll();
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener Método por ESTADO", description = "Get Payment Method By STATUS")
    public List<PaymentMethod> findByStatus(@PathVariable Boolean status) {
        return paymentMethodService.findByStatus(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener los Método de Pago por ID", description = "Get Payment Method By ID")
    public Optional<PaymentMethod> findById(@PathVariable Integer id) {
        return paymentMethodService.findById(id);
    }

    @PostMapping("/save")
    @Operation(summary = "Guardar Método de Pago", description = "Save Payment Method")
    public PaymentMethod save(@RequestBody PaymentMethod paymentMethod) {
        return paymentMethodService.save(paymentMethod);
    }

    // Mapear Endpoint Actualizar - tipo PUT en POSTMAN
    @PutMapping("/update/{id}")
    @Operation(summary = "Actualizar Método de Pago", description = "Update Payment Method")
    public PaymentMethod update(@PathVariable Integer id, @RequestBody PaymentMethod paymentMethod) {
        return paymentMethodService.update(paymentMethod);
    }

    // Mapear Endpoint Eliminar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/delete/{id}")
    @Operation(summary = "Eliminado Lógico de Método de Pago", description = "Logical Delete Payment Method")
    public PaymentMethod delete(@PathVariable Integer id) {
        return paymentMethodService.delete(id);
    }

    // Mapear Endpoint Restaurar (Cambio de Estado) por ID - tipo PATCH en POSTMAN
    @PatchMapping("/restore/{id}")
    @Operation(summary = "Restaurado Lógico de Método de Pago", description = "Logical Restore Payment Method")
    public PaymentMethod restore(@PathVariable Integer id) {
        return paymentMethodService.restore(id);
    }

}
