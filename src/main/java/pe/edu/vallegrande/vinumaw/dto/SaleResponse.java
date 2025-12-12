package pe.edu.vallegrande.vinumaw.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class SaleResponse {

    private Integer saleId;
    private ClientDto client;
    private EmployeeDto employee;
    private PaymentMethodDto paymentMethod;
    private LocalDateTime saleDate;
    private Double total;
    private Boolean status;
    private List<ProductDetailDto> products;

    // --- Subclases internas DTO ---
    @Data
    public static class ClientDto {
        private Integer clientId;
        private String docNum;
        private String name;
        private String surnames;
    }

    @Data
    public static class EmployeeDto {
        private Integer employeeId;
        private String docNum;
        private String name;
        private String surnames;
    }

    @Data
    public static class PaymentMethodDto {
        private Integer paymentMethodId;
        private String name;
        private String description;
        private BigDecimal extraCharges;
    }

    @Data
    public static class ProductDetailDto {
        private Integer productId;
        private String name;
        private BigDecimal unitPrice;
        private Integer amount;
        private BigDecimal subtotal;
    }
}
