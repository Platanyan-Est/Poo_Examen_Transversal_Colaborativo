package dev.platanyan.poo_examen.repository;

import dev.platanyan.poo_examen.dao.ClienteDao;
import dev.platanyan.poo_examen.model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    private final ClienteDao clienteDao;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepository(ClienteDao clienteDao) {
        if (clienteDao == null) {
            throw new IllegalArgumentException("ClienteDao no puede ser nulo.");
        }
        this.clienteDao = clienteDao;
    }

    public void cargar() {
        clientes.clear();
        clientes.addAll(clienteDao.listarTodos());
    }

    public List<Cliente> listar() {
        return new ArrayList<>(clientes);
    }

    public Cliente buscarPorRut(String rut) {
        if (rut == null) {
            return null;
        }
        String normalizado = rut.trim();
        for (Cliente c : clientes) {
            if (c.getRut().equalsIgnoreCase(normalizado)) {
                return c;
            }
        }
        return null;
    }

    public void registrar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        if (clienteDao.insertar(cliente)) {
            clientes.add(cliente);
        }
    }

    public void actualizar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (clienteDao.actualizar(cliente)) {
            for (int i = 0; i < clientes.size(); i++) {
                if (clientes.get(i).equals(cliente)) {
                    clientes.set(i, cliente);
                    break;
                }
            }
        }
    }
}