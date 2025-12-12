package pe.edu.vallegrande.vinumaw.service.impl;

import pe.edu.vallegrande.vinumaw.model.Purchase;
import pe.edu.vallegrande.vinumaw.model.PurchaseDetail;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl {

    private final EntityManager em;

    // CREAR
    @Transactional
    public Purchase create(Integer suppliersId, List<Map<String, Object>> items) {
        Purchase purchase = new Purchase();
        purchase.setSuppliersId(suppliersId);
        purchase.setDate(LocalDateTime.now());
        purchase.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> item : items) {
            Integer supplyId = (Integer) item.get("supplyId");
            Integer quantity = (Integer) item.get("quantity");
            BigDecimal unitPrice = new BigDecimal(item.get("unitPrice").toString());

            PurchaseDetail detail = new PurchaseDetail(purchase, supplyId, quantity, unitPrice);
            purchase.getDetails().add(detail);

            total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        }

        purchase.setTotal(total);
        em.persist(purchase);
        return purchase;
    }

    // LISTAR ACTIVOS
    @Transactional(readOnly = true)
    public List<Purchase> listActive() {
        return em.createQuery("SELECT p FROM Purchase p WHERE p.status = true", Purchase.class)
                .getResultList();
    }

    // OBTENER POR ID
    @Transactional(readOnly = true)
    public Purchase getById(Integer id) {
        return em.find(Purchase.class, id);
    }

    // ELIMINAR LÓGICO
    @Transactional
    public Purchase delete(Integer id) {
        Purchase purchase = em.find(Purchase.class, id);
        if (purchase != null && purchase.getStatus()) {
            purchase.setStatus(false);
            purchase.setDeletedAt(LocalDateTime.now());
            em.merge(purchase);
        }
        return purchase;
    }

    // RESTAURAR
    @Transactional
    public Purchase restore(Integer id) {
        Purchase purchase = em.find(Purchase.class, id);
        if (purchase != null && !purchase.getStatus()) {
            purchase.setStatus(true);
            purchase.setRestoredAt(LocalDateTime.now());
            em.merge(purchase);
        }
        return purchase;
    }
}