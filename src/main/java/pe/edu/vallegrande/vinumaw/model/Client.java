package pe.edu.vallegrande.vinumaw.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(schema = "master", name = "client") // <-- Debe coincidir con el esquema y tabla real
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", length = 60, nullable = false)
    private String name;

    @Column(name = "surnames", length = 80, nullable = false)
    private String surnames;

    @Column(name = "phone_num", length = 9, nullable = false)
    private String phoneNum;

    @Column(name = "doc_type", length = 3, nullable = false)
    private String docType;

    @Column(name = "doc_num", length = 15, nullable = false)
    private String docNum;

    @Column(name = "status", nullable = false)
    private Boolean status;

    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;

    @PrePersist
    protected void onCreate() {
        if (addedAt == null) {
            addedAt = LocalDateTime.now();
        }
    }
}