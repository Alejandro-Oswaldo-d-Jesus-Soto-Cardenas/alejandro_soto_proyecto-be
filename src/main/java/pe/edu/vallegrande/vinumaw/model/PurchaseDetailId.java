package pe.edu.vallegrande.vinumaw.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Embeddable
@Getter @Setter
public class PurchaseDetailId implements Serializable {
    @Column(name = "purchase_id")
    private Integer purchaseId;

    @Column(name = "supply_id")
    private Integer supplyId;

    public PurchaseDetailId() {}
    public PurchaseDetailId(Integer purchaseId, Integer supplyId) {
        this.purchaseId = purchaseId;
        this.supplyId = supplyId;
    }
}