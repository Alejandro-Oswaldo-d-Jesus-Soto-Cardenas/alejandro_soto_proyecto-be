package pe.edu.vallegrande.vinumaw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(schema = "master", name = "product")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150, unique = true)
    @NotBlank(message = "El nombre es requerido")
    @Size(max = 150, message = "El nombre no debe exceder 150 caracteres")
    private String name;

    @Column(nullable = false, length = 30)
    @NotBlank(message = "La categoría es requerida")
    @Size(max = 30, message = "La categoría no debe exceder 30 caracteres")
    private String category;

    @Column(nullable = false)
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock = 0;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio unitario es requerido")
    @DecimalMin(value = "0.0", message = "El precio unitario no puede ser negativo")
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Boolean status = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column
    @Min(value = 0, message = "El volumen no puede ser negativo")
    private Integer volumeMl;

    @Column(precision = 5, scale = 2)
    @DecimalMin(value = "0.0", message = "El porcentaje de alcohol no puede ser negativo")
    @DecimalMax(value = "100.0", message = "El porcentaje de alcohol no puede exceder 100")
    private BigDecimal alcoholPercentage;

}