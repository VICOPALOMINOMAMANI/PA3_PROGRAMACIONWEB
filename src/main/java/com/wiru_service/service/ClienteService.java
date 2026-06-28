package com.wiru_service.service;

import com.wiru_service.model.Cliente;
import com.wiru_service.repository.ClienteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Page<Cliente> listarClientes(Pageable pageable) {
        return clienteRepository.findAll(pageable);
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    public Cliente buscarPorRuc(String ruc) {
        return clienteRepository.findByRuc(ruc)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con RUC: " + ruc));
    }

    public Page<Cliente> buscarPorNombre(String nombre, Pageable pageable) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    public Cliente guardarCliente(Cliente cliente) {
        if (clienteRepository.existsByRuc(cliente.getRuc())) {
            throw new RuntimeException("Ya existe un cliente con el RUC: " + cliente.getRuc());
        }

        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Error al guardar cliente. Verifica que el RUC no esté duplicado.");
        }
    }

    public Cliente actualizarCliente(Long id, Cliente datos) {
        Cliente cliente = buscarPorId(id);

        cliente.setNombre(datos.getNombre());
        cliente.setRuc(datos.getRuc());
        cliente.setCorreo(datos.getCorreo());
        cliente.setDireccion(datos.getDireccion());

        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Error al actualizar cliente. El RUC puede estar duplicado.");
        }
    }

    public void eliminarCliente(Long id) {
        Cliente cliente = buscarPorId(id);
        clienteRepository.delete(cliente);
    }
}