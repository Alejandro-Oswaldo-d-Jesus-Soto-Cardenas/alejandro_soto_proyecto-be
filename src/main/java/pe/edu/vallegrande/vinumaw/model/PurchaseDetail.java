package pe.edu.vallegrande.vinumaw.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_details", schema = "auxiliary")  // SCHEMA = auxiliary
@IdClass(PurchaseDetailId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseDetail {

    @Id
    @Column(name = "purchase_id")
    private Integer purchaseId;

    @Id
    @Column(name = "supply_id")
    private Integer supplyId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    // RELACIÓN CON PURCHASE
    @ManyToOne
    @MapsId("purchaseId")
    @JoinColumn(name = "purchase_id", insertable = false, updatable = false)
    @JsonIgnore
    private Purchase purchase;

    // CONSTRUCTOR
    public PurchaseDetail(Purchase purchase, Integer supplyId, Integer quantity, BigDecimal unitPrice) {
        this.purchase = purchase;
        this.purchaseId = purchase.getId();
        this.supplyId = supplyId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
}