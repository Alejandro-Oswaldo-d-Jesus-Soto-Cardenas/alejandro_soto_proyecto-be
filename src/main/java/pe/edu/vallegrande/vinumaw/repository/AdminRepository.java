package pe.edu.vallegrande.vinumaw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.vallegrande.vinumaw.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    List<Admin> findByStatus(Boolean status);
    Admin findByEmail(String email);
}
