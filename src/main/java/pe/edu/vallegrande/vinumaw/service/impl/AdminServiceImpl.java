package pe.edu.vallegrande.vinumaw.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import pe.edu.vallegrande.vinumaw.model.Admin;
import pe.edu.vallegrande.vinumaw.repository.AdminRepository;
import pe.edu.vallegrande.vinumaw.service.AdminService;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;

    public AdminServiceImpl(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    @Override
    public List<Admin> findByStatus(Boolean status) {
        return adminRepository.findByStatus(status);
    }

    @Override
    public Optional<Admin> findById(Integer id) {
        return adminRepository.findById(id);
    }

    @Override
    public Admin save(Admin admin) {
        admin.setStatus(true);
        admin.setAddedAt(LocalDateTime.now());
        return adminRepository.save(admin);
    }

    @Override
    public Admin update(Admin admin) {
        Admin existing = adminRepository.findById(admin.getId())
                .orElseThrow(() -> new RuntimeException("Admin no encontrado"));
        admin.setAddedAt(existing.getAddedAt());
        admin.setUpdatedAt(LocalDateTime.now());
        return adminRepository.save(admin);
    }

    @Override
    public Admin delete(Integer id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin no encontrado"));
        admin.setStatus(false);
        admin.setDeletedAt(LocalDateTime.now());
        return adminRepository.save(admin);
    }

    @Override
    public Admin restore(Integer id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin no encontrado"));
        admin.setStatus(true);
        admin.setRestoredAt(LocalDateTime.now());
        return adminRepository.save(admin);
    }

    @Override
    public Admin login(String email, String password) {
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null && admin.getPassword().equals(password)) {
            return admin;
        }
        return null;
    }
}
