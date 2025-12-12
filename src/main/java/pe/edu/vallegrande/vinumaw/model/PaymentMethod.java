package pe.edu.vallegrande.vinumaw.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(schema = "auxiliary", name = "payment_method")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Nombre de la opción
    @Column(name = "name", nullable = false, length = 55)
    private String name;

    // Descripción opcional
    @Column(name = "description", length = 200)
    private String description;

    // Estado (true = activo, false = inactivo)
    @Column(name = "status", nullable = false)
    private Boolean status = true;

    // Fecha de creación
    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    // Fecha de última actualización
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Cargos extra asociados al método de pago
    @Column(name = "extra_charges", precision = 10, scale = 2, nullable = false)
    private BigDecimal extraCharges = BigDecimal.ZERO;

    // Callbacks automáticos para timestamps
    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
