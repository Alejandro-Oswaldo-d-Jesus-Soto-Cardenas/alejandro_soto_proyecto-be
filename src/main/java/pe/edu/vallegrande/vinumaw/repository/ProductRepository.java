package pe.edu.vallegrande.vinumaw.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.vallegrande.vinumaw.model.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByStatus(boolean status);
}