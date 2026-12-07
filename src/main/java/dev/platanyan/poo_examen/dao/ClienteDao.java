package dev.platanyan.poo_examen.dao;

import dev.platanyan.poo_examen.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteDao {
    List<Cliente> listarTodos();
    Optional<Cliente> buscarPorRut(String rut);
    boolean insertar(Cliente cliente);
    boolean actualizar(Cliente cliente);
    boolean eliminarPorRut(String rut);
}
