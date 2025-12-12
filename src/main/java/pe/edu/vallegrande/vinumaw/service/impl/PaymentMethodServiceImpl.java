package pe.edu.vallegrande.vinumaw.service.impl;

import pe.edu.vallegrande.vinumaw.model.PaymentMethod;
import pe.edu.vallegrande.vinumaw.repository.PaymentMethodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vinumaw.service.PaymentMethodService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PaymentMethodServiceImpl implements PaymentMethodService {

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Override
    public List<PaymentMethod> findAll() {
        return paymentMethodRepository.findAll();
    }

    @Override
    public List<PaymentMethod> findByStatus(Boolean status) {
        return paymentMethodRepository.findByStatus(status);
    }

    @Override
    public Optional<PaymentMethod> findById(Integer id) {
        return paymentMethodRepository.findById(id);
    }

    @Override
    public PaymentMethod save(PaymentMethod paymentMethod) {
        paymentMethod.setStatus(true); // Activo
        paymentMethod.setAddedAt(LocalDateTime.now());
        return paymentMethodRepository.save(paymentMethod);
    }

    @Override
    public PaymentMethod update(PaymentMethod paymentMethod) {
        paymentMethod.setStatus(true);
        return paymentMethodRepository.save(paymentMethod);
    }

    @Override
    public PaymentMethod delete(Integer id) {
        PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment Method not found"));
        paymentMethod.setStatus(false); // 0 = Inactivo
        return paymentMethodRepository.save(paymentMethod);
    }

    @Override
    public PaymentMethod restore(Integer id) {
        Optional<PaymentMethod> optionalEmployee = paymentMethodRepository.findById(id);
        if (optionalEmployee.isPresent()) {
            PaymentMethod paymentMethod = optionalEmployee.get();
            paymentMethod.setStatus(true);  // 1 = activo
            paymentMethodRepository.save(paymentMethod);
        }
        return null;
    }
}