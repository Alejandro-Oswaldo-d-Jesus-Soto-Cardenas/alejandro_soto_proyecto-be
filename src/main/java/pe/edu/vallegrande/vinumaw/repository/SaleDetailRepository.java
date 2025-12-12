package pe.edu.vallegrande.vinumaw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vinumaw.model.SaleDetail;

@Repository
public interface SaleDetailRepository extends JpaRepository<SaleDetail, Integer> {

    // Busca todos los detalles de una venta específica
    List<SaleDetail> findBySale_Id(Integer saleId);
}
