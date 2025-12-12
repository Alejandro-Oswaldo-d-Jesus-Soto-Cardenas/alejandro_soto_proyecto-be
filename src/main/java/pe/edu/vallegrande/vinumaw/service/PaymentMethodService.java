package pe.edu.vallegrande.vinumaw.service;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.vallegrande.vinumaw.model.PaymentMethod;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodService{
    List<PaymentMethod> findAll();
    Optional<PaymentMethod> findById(Integer id);
    List<PaymentMethod> findByStatus(Boolean status);
    PaymentMethod save(PaymentMethod employee);
    PaymentMethod update(PaymentMethod employee);
    PaymentMethod delete(Integer id);
    PaymentMethod restore(Integer id);


}