package pe.edu.vallegrande.vinumaw.service;

import pe.edu.vallegrande.vinumaw.model.Product;

import java.util.List;

public interface ProductService {

    List<Product> getAll();

    Product getById(Integer id);

    Product create(Product product);

    Product update(Integer id, Product product);

    void delete(Integer id);

    void logicalDelete(Integer id);

    void restore(Integer id);

    List<Product> getByState(boolean active);
}