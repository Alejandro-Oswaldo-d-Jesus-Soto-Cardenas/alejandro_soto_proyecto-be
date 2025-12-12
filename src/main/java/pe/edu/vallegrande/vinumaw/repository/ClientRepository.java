package pe.edu.vallegrande.vinumaw.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.vallegrande.vinumaw.model.Client;

public interface ClientRepository extends JpaRepository<Client, Integer> {
    List<Client> findByStatus(Boolean status);
}