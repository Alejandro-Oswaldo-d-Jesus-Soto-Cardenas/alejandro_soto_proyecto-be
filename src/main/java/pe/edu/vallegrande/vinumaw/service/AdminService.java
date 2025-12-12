package pe.edu.vallegrande.vinumaw.service;

import java.util.List;
import java.util.Optional;
import pe.edu.vallegrande.vinumaw.model.Admin;

public interface AdminService {
    List<Admin> findAll();
    List<Admin> findByStatus(Boolean status);
    Optional<Admin> findById(Integer id);
    Admin save(Admin admin);
    Admin update(Admin admin);
    Admin delete(Integer id);
    Admin restore(Integer id);
    Admin login(String email, String password); // comparar hash
}
