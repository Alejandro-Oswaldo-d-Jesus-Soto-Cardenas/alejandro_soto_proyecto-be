package pe.edu.vallegrande.vinumaw.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.vinumaw.model.Product;
import pe.edu.vallegrande.vinumaw.repository.ProductRepository;
import pe.edu.vallegrande.vinumaw.service.ProductService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository repository;

    @Override
    public List<Product> getAll() {
        return repository.findAll();
    }

    @Override
    public Product getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    @Override
    public Product create(Product product) {
        product.setId(null); // Asegura que el ID sea nulo para forzar una inserción
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return repository.save(product);
    }

    @Override
    public Product update(Integer id, Product product) {
        Product existing = getById(id);
        existing.setName(product.getName());
        existing.setCategory(product.getCategory());
        existing.setStock(product.getStock());
        existing.setUnitPrice(product.getUnitPrice());
        existing.setStatus(product.getStatus());
        existing.setVolumeMl(product.getVolumeMl());
        existing.setAlcoholPercentage(product.getAlcoholPercentage());
        existing.setUpdatedAt(LocalDateTime.now());
        return repository.save(existing);
    }

    @Override
    public void delete(Integer id) {
        repository.deleteById(id); // Nota: Esto elimina físicamente. Considera quitarlo si usas eliminación lógica.
    }

    @Override
    public void logicalDelete(Integer id) {
        Product product = getById(id);
        product.setStatus(false);
        product.setUpdatedAt(LocalDateTime.now());
        repository.save(product);
    }

    @Override
    public void restore(Integer id) {
        Product product = getById(id);
        product.setStatus(true);
        product.setUpdatedAt(LocalDateTime.now());
        repository.save(product);
    }

    @Override
    public List<Product> getByState(boolean active) {
        return repository.findByStatus(active);
    }
}