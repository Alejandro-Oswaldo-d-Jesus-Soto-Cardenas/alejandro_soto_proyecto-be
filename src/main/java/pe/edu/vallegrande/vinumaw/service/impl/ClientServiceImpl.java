package pe.edu.vallegrande.vinumaw.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import pe.edu.vallegrande.vinumaw.model.Client;
import pe.edu.vallegrande.vinumaw.repository.ClientRepository;
import pe.edu.vallegrande.vinumaw.service.ClientService;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // 🔍 Listar todos los clientes
    @Override
    public List<Client> findAll() {
        log.info("Listando todos los clientes...");
        return clientRepository.findAll();
    }

    // 🔍 Listar clientes por estado (true = activo, false = inactivo)
    @Override
    public List<Client> findByStatus(Boolean status) {
        log.info("Listando clientes con estado: {}", status);
        return clientRepository.findByStatus(status);
    }

    // 🔍 Buscar cliente por ID
    @Override
    public Optional<Client> findById(Integer id) {
        log.info("Buscando cliente con ID: {}", id);
        return clientRepository.findById(id);
    }

    // ✅ Registrar nuevo cliente
    @Override
    public Client save(Client client) {
        log.info("Registrando nuevo cliente: {}", client);
        client.setStatus(true); // Activo
        client.setAddedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    // ✏️ Actualizar cliente existente
    @Override
    public Client update(Client client) {
        log.info("Actualizando cliente: {}", client);

        Client existing = clientRepository.findById(client.getId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + client.getId()));

        // Mantener la fecha de registro original
        client.setAddedAt(existing.getAddedAt());
        client.setStatus(true);
        client.setUpdatedAt(LocalDateTime.now());

        return clientRepository.save(client);
    }

    // ❌ Eliminación lógica (marcar como inactivo)
    @Override
    public Client delete(Integer id) {
        log.info("Eliminando cliente con ID: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

        client.setStatus(false); // Inactivo
        client.setDeletedAt(LocalDateTime.now());

        return clientRepository.save(client);
    }

    // ♻️ Restaurar cliente eliminado
    @Override
    public Client restore(Integer id) {
        log.info("Restaurando cliente con ID: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

        client.setStatus(true); // Activo
        client.setRestoredAt(LocalDateTime.now());

        return clientRepository.save(client);
    }
}
