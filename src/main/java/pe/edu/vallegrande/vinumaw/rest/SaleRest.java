package pe.edu.vallegrande.vinumaw.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vinumaw.dto.SaleRequest;
import pe.edu.vallegrande.vinumaw.dto.SaleResponse;
import pe.edu.vallegrande.vinumaw.service.SaleService;
import java.util.List;

@CrossOrigin(origins = "*")          // ✅ Permitir Conexión con Angular
@RestController
@RequestMapping("/v1/api/sale")     // http://localhost:8088/v1/api/sale
@Tag(name = "API de Ventas", description = "API for Sale management")
public class SaleRest {

    private final SaleService saleService;

    public SaleRest(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    @Operation(summary = "Obtener Todos las Ventas", description = "Get All Sales")
    public List<SaleResponse> findAll() {
        return saleService.findAll();
    }

    @PostMapping("/save")
    @Operation(summary = "Guardar Venta", description = "Save Sale")
    public SaleResponse save(@RequestBody SaleRequest saleRequest) {
        return saleService.save(saleRequest);
    }

}
