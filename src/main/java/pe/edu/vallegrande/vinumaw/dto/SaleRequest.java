package pe.edu.vallegrande.vinumaw.dto;

import java.util.List;
import lombok.Data;

@Data
public class SaleRequest {

    private Integer clientId;
    private Integer employeeId;
    private Integer paymentMethodId;
    private List<ProductRequest> products;

    @Data
    public static class ProductRequest {
        private Integer productId;
        private Integer Amount;
    }
}
