package pe.edu.vallegrande.vinumaw.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(schema = "master", name = "employee") // <-- Debe coincidir con el esquema y tabla real
@Data
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El nombre es obligatorio")
    @Size(max = 60, message = "El nombre no puede exceder 60 caracteres")
    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @NotNull(message = "Los apellidos son obligatorios")
    @Size(max = 80, message = "Los apellidos no pueden exceder 80 caracteres")
    @Column(name = "surnames", nullable = false, length = 80)
    private String surnames;

    @NotNull(message = "El número de teléfono es obligatorio")
    @Size(min = 9, max = 9, message = "El número de teléfono debe tener 9 dígitos")
    @Column(name = "phone_num", nullable = false, length = 9)
    private String phoneNum;

    @NotNull(message = "El tipo de documento es obligatorio")
    @Size(max = 3, message = "El tipo de documento no puede exceder 3 caracteres")
    @Column(name = "doc_type", nullable = false, length = 3)
    private String docType;

    @NotNull(message = "El número de documento es obligatorio")
    @Size(min = 8, max = 15, message = "El número de documento debe tener 8 dígitos")
    @Column(name = "doc_num", nullable = false, length = 8)
    private String docNum;

    @NotNull(message = "El puesto es obligatorio")
    @Size(max = 50, message = "El puesto no puede exceder 50 caracteres")
    @Column(name = "position", nullable = false, length = 50)
    private String position;

    @NotNull(message = "El salario es obligatorio")
    @Column(name = "salary", nullable = false, precision = 8, scale = 2)
    private BigDecimal salary;

    @NotNull(message = "El estado es obligatorio")
    @Column(name = "status", nullable = false)
    private Boolean status;

    @Column(name = "employed_at", nullable = false)
    private LocalDateTime employedAt;
}