package pe.edu.vallegrande.vinumaw.service;

import java.util.List;
import java.util.Optional;

import pe.edu.vallegrande.vinumaw.model.Client;

public interface ClientService {
    List<Client> findAll();
    List<Client> findByStatus(Boolean status);
    Optional<Client> findById(Integer id);
    Client save(Client client);
    Client update(Client client);
    Client delete(Integer id);
    Client restore(Integer id);
}